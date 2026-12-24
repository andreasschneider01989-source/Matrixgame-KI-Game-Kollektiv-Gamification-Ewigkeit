package de.matrixgame.llm.client.demo;

import de.matrixgame.llm.client.ChatCompletion;
import de.matrixgame.llm.client.ChatMessage;
import de.matrixgame.llm.client.OpenAiCompatibleChatClient;

import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.Optional;

/** Small Eclipse-runnable example; it never executes model output as code. */
public final class QuickStart {

    private QuickStart() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            System.out.println("Usage: QuickStart <prompt text>");
            System.out.println("Configure MATRIXGAME_LLM_ENDPOINT and MATRIXGAME_LLM_MODEL first.");
            return;
        }

        String endpoint = System.getenv().getOrDefault(
                "MATRIXGAME_LLM_ENDPOINT",
                "http://127.0.0.1:1234/v1/chat/completions");
        String model = System.getenv().getOrDefault("MATRIXGAME_LLM_MODEL", "local-model");
        Optional<String> apiKey = Optional.ofNullable(System.getenv("MATRIXGAME_LLM_API_KEY"));

        OpenAiCompatibleChatClient client = new OpenAiCompatibleChatClient(
                URI.create(endpoint), model, Duration.ofSeconds(45), apiKey);

        ChatCompletion completion = client.complete(List.of(
                ChatMessage.system("You are a concise, careful Java development assistant."),
                ChatMessage.user(String.join(" ", args))));

        System.out.println("Model: " + completion.model());
        System.out.println(completion.content());
    }
}
