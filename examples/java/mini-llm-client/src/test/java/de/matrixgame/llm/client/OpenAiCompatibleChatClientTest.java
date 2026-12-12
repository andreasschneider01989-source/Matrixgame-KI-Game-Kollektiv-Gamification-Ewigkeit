package de.matrixgame.llm.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OpenAiCompatibleChatClientTest {

    private static final ObjectMapper JSON = new ObjectMapper();

    private HttpServer server;
    private final AtomicReference<String> lastMethod = new AtomicReference<>();
    private final AtomicReference<String> lastAuthorization = new AtomicReference<>();
    private final AtomicReference<String> lastRequestBody = new AtomicReference<>();
    private final AtomicReference<String> responseBody = new AtomicReference<>(
            "{\"model\":\"mock-model\",\"choices\":[{\"message\":{\"role\":\"assistant\",\"content\":\"Hello from mock\"}}]}");
    private final AtomicInteger responseStatus = new AtomicInteger(200);

    @BeforeEach
    void startMockServer() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/v1/chat/completions", exchange -> {
            lastMethod.set(exchange.getRequestMethod());
            lastAuthorization.set(exchange.getRequestHeaders().getFirst("Authorization"));
            lastRequestBody.set(new String(exchange.getRequestBody().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8));
            byte[] body = responseBody.get().getBytes(java.nio.charset.StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
            exchange.sendResponseHeaders(responseStatus.get(), body.length);
            try (var output = exchange.getResponseBody()) {
                output.write(body);
            }
        });
        server.start();
    }

    @AfterEach
    void stopMockServer() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void sendsOpenAiCompatibleRequestAndParsesFirstChoice() throws Exception {
        OpenAiCompatibleChatClient client = client(Optional.of("test-token"));

        ChatCompletion answer = client.complete(List.of(
                ChatMessage.system("Be concise."),
                ChatMessage.user("Say hello.")));

        assertEquals("mock-model", answer.model());
        assertEquals("Hello from mock", answer.content());
        assertEquals("POST", lastMethod.get());
        assertEquals("Bearer test-token", lastAuthorization.get());

        JsonNode request = JSON.readTree(lastRequestBody.get());
        assertEquals("demo-model", request.path("model").asText());
        assertEquals("system", request.path("messages").get(0).path("role").asText());
        assertEquals("Be concise.", request.path("messages").get(0).path("content").asText());
        assertEquals("user", request.path("messages").get(1).path("role").asText());
        assertEquals("Say hello.", request.path("messages").get(1).path("content").asText());
    }

    @Test
    void omitsAuthorizationHeaderWhenNoApiKeyIsConfigured() throws Exception {
        client(Optional.empty()).complete(List.of(ChatMessage.user("Local model test")));

        assertNull(lastAuthorization.get());
        assertTrue(lastRequestBody.get().contains("Local model test"));
    }

    @Test
    void refusesPlainHttpForNonLoopbackEndpoints() {
        URI remoteHttp = URI.create("http://api.example.test/v1/chat/completions");

        assertThrows(IllegalArgumentException.class, () -> new OpenAiCompatibleChatClient(
                remoteHttp, "remote-model", Duration.ofSeconds(3), Optional.of("token")));
    }

    @Test
    void reportsHttpErrorsWithoutEchoingTheResponseBody() {
        responseStatus.set(503);
        responseBody.set("provider error with possibly sensitive prompt text");

        LlmClientException exception = assertThrows(
                LlmClientException.class,
                () -> client(Optional.empty()).complete(List.of(ChatMessage.user("Hello"))));

        assertEquals(503, exception.httpStatusCode());
        assertFalse(exception.getMessage().contains("sensitive prompt text"));
    }

    @Test
    void reportsInvalidJsonResponse() {
        responseBody.set("not-json");

        LlmClientException exception = assertThrows(
                LlmClientException.class,
                () -> client(Optional.empty()).complete(List.of(ChatMessage.user("Hello"))));

        assertEquals(200, exception.httpStatusCode());
        assertTrue(exception.getMessage().contains("invalid JSON"));
    }

    @Test
    void rejectsResponsesWithoutTextualAssistantContent() {
        responseBody.set("{\"choices\":[{\"message\":{\"content\":null}}]}");

        LlmClientException exception = assertThrows(
                LlmClientException.class,
                () -> client(Optional.empty()).complete(List.of(ChatMessage.user("Hello"))));

        assertEquals(200, exception.httpStatusCode());
        assertTrue(exception.getMessage().contains("no textual"));
    }

    @Test
    void rejectsEmptyMessagesBeforeSendingARequest() {
        OpenAiCompatibleChatClient client = client(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> client.complete(List.of()));
        assertNull(lastMethod.get());
    }

    private OpenAiCompatibleChatClient client(Optional<String> apiKey) {
        URI endpoint = URI.create("http://127.0.0.1:" + server.getAddress().getPort()
                + "/v1/chat/completions");
        return new OpenAiCompatibleChatClient(endpoint, "demo-model", Duration.ofSeconds(3), apiKey);
    }
}
