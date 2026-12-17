package de.matrixgame.llm.client;

import java.io.IOException;

/** An HTTP or response-format error from an LLM endpoint. */
public final class LlmClientException extends IOException {

    private static final long serialVersionUID = 1L;

    private final int httpStatusCode;

    public LlmClientException(String message, int httpStatusCode) {
        super(message);
        this.httpStatusCode = httpStatusCode;
    }

    public LlmClientException(String message, int httpStatusCode, Throwable cause) {
        super(message, cause);
        this.httpStatusCode = httpStatusCode;
    }

    /** Returns the HTTP status, or {@code 0} when no HTTP response status is available. */
    public int httpStatusCode() {
        return httpStatusCode;
    }
}
