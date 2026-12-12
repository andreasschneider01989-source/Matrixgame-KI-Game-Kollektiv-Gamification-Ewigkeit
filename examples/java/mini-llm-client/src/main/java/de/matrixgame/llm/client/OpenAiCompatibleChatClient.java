package de.matrixgame.llm.client;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

/**
 * Minimal client for providers implementing the OpenAI-compatible
 * {@code POST /v1/chat/completions} request shape.
 *
 * <p>The endpoint URI must include the complete chat-completions path.
 * No credentials are loaded or stored automatically.</p>
 */
public final class OpenAiCompatibleChatClient {

    private static final ObjectMapper JSON = new ObjectMapper();

    private final URI endpoint;
    private final String model;
    private final Duration timeout;
    private final Optional<String> apiKey;
    private final HttpClient httpClient;

    public OpenAiCompatibleChatClient(
            URI endpoint,
            String model,
            Duration timeout,
            Optional<String> apiKey) {
        this.endpoint = validateEndpoint(endpoint);
        this.model = requireText(model, "model");
        this.timeout = validateTimeout(timeout);
        this.apiKey = Objects.requireNonNull(apiKey, "apiKey")
                .map(String::trim)
                .filter(value -> !value.isEmpty());
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(this.timeout)
                .version(HttpClient.Version.HTTP_1_1)
                .build();
    }

    /** Sends messages and returns the first textual assistant choice. */
    public ChatCompletion complete(List<ChatMessage> messages)
            throws IOException, InterruptedException {
        Objects.requireNonNull(messages, "messages");
        if (messages.isEmpty()) {
            throw new IllegalArgumentException("At least one message is required.");
        }
        if (messages.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("Messages must not contain null entries.");
        }

        ObjectNode payload = JSON.createObjectNode();
        payload.put("model", model);
        ArrayNode messageArray = payload.putArray("messages");
        for (ChatMessage message : messages) {
            ObjectNode item = messageArray.addObject();
            item.put("role", message.role().wireValue());
            item.put("content", message.content());
        }

        final String requestJson;
        try {
            requestJson = JSON.writeValueAsString(payload);
        } catch (JsonProcessingException exception) {
            throw new LlmClientException("Could not encode the chat request as JSON.", 0, exception);
        }

        HttpRequest.Builder request = HttpRequest.newBuilder(endpoint)
                .timeout(timeout)
                .header("Accept", "application/json")
                .header("Content-Type", "application/json; charset=utf-8")
                .POST(HttpRequest.BodyPublishers.ofString(requestJson, StandardCharsets.UTF_8));

        apiKey.ifPresent(value -> request.header("Authorization", "Bearer " + value));

        HttpResponse<String> response = httpClient.send(
                request.build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            // Deliberately omit the response body: providers can echo private prompts in errors.
            throw new LlmClientException(
                    "LLM endpoint returned HTTP " + response.statusCode() + ".",
                    response.statusCode());
        }

        final JsonNode root;
        try {
            root = JSON.readTree(response.body());
        } catch (JsonProcessingException exception) {
            throw new LlmClientException(
                    "LLM endpoint returned invalid JSON.", response.statusCode(), exception);
        }

        if (root == null || !root.isObject()) {
            throw new LlmClientException(
                    "LLM endpoint returned a JSON value that is not an object.",
                    response.statusCode());
        }

        JsonNode content = root.path("choices").path(0).path("message").path("content");
        if (!content.isTextual() || content.asText().isBlank()) {
            throw new LlmClientException(
                    "LLM response has no textual choices[0].message.content field.",
                    response.statusCode());
        }

        JsonNode responseModel = root.path("model");
        String resolvedModel = responseModel.isTextual() && !responseModel.asText().isBlank()
                ? responseModel.asText()
                : model;
        return new ChatCompletion(resolvedModel, content.asText());
    }

    private static URI validateEndpoint(URI endpoint) {
        Objects.requireNonNull(endpoint, "endpoint");
        String scheme = endpoint.getScheme();
        String host = endpoint.getHost();
        if (!endpoint.isAbsolute()
                || host == null
                || !("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))
                || endpoint.getUserInfo() != null
                || endpoint.getFragment() != null) {
            throw new IllegalArgumentException(
                    "Endpoint must be an absolute HTTP(S) URI without user-info or fragment.");
        }
        if ("http".equalsIgnoreCase(scheme) && !isLoopbackHost(host)) {
            throw new IllegalArgumentException(
                    "Plain HTTP is allowed only for a loopback endpoint; use HTTPS remotely.");
        }
        return endpoint;
    }

    private static boolean isLoopbackHost(String host) {
        String normalized = host.toLowerCase(Locale.ROOT);
        return normalized.equals("localhost")
                || normalized.equals("127.0.0.1")
                || normalized.equals("::1")
                || normalized.equals("[::1]");
    }

    private static Duration validateTimeout(Duration timeout) {
        Objects.requireNonNull(timeout, "timeout");
        if (timeout.isZero() || timeout.isNegative()) {
            throw new IllegalArgumentException("timeout must be greater than zero.");
        }
        return timeout;
    }

    private static String requireText(String value, String name) {
        Objects.requireNonNull(value, name);
        if (value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank.");
        }
        return value.trim();
    }
}
