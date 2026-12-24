package de.matrixgame.llm.client;

import java.util.Objects;

/** The text response returned by the first choice of a chat-completions response. */
public record ChatCompletion(String model, String content) {

    public ChatCompletion {
        Objects.requireNonNull(model, "model");
        Objects.requireNonNull(content, "content");
        if (content.isBlank()) {
            throw new IllegalArgumentException("Completion content must not be blank.");
        }
    }
}
