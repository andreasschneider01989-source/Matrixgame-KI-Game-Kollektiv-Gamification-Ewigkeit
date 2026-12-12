# Matrixgame Mini LLM Client 0.1

A small Java 21 Maven module that lets Matrixgame code send chat messages to an OpenAI-compatible HTTP endpoint. It uses Java's built-in java.net.http.HttpClient; Jackson is used only for JSON handling.

This is the first adapter slice, **not an Eclipse plugin**. Import the project into Eclipse, run the included QuickStart class, and then reuse OpenAiCompatibleChatClient from a simulation or UI component. A future Eclipse editor assistant (chat panel, inline suggestions, context selection) would be a separate integration layer.

## Scope and limits

- Sends system, user, and assistant messages to a configured chat-completions URL.
- Supports an optional Bearer token supplied at runtime.
- Uses a request/connect timeout and reports HTTP or malformed-response errors.
- Returns the first textual assistant choice.
- No provider-specific SDK, API key in source control, streaming, tools/function calling, image input, retries, or automatic execution of generated code.
- The CI tests use a local mock HTTP server. They do **not** call an external model or require a paid API key.

## Import into Eclipse

1. Ensure Eclipse uses a JDK 21 installation: **Window → Preferences → Java → Installed JREs**.
2. Select **File → Import → Maven → Existing Maven Projects**.
3. Choose this folder (examples/java/mini-llm-client) and finish the import.
4. Right-click the project → **Maven → Update Project** if Eclipse has not resolved dependencies.
5. Run OpenAiCompatibleChatClientTest as a JUnit test, or run de.matrixgame.llm.client.demo.QuickStart as a Java application.

Command-line equivalent from this folder:

~~~powershell
mvn clean verify
~~~

## Configure a local or remote model

QuickStart reads these environment variables:

| Variable | Required | Example |
|---|---:|---|
| MATRIXGAME_LLM_ENDPOINT | No | http://127.0.0.1:1234/v1/chat/completions |
| MATRIXGAME_LLM_MODEL | No | your-local-model-id |
| MATRIXGAME_LLM_API_KEY | Only if the provider requires it | Set outside the repository |

The default endpoint is an example local server address. The model server must already be running and expose the compatible route; the default model ID is only a placeholder. For a remote provider, use its documented full chat-completions URL and HTTPS. Never paste a real token into Java source, a GitHub issue, a console transcript, or this repository.

In Eclipse, set the variables in **Run Configurations → Environment** for the QuickStart launch. For a local endpoint that does not require authentication, leave MATRIXGAME_LLM_API_KEY unset. Add a prompt in the program arguments.

## Reuse in Java

~~~java
URI endpoint = URI.create(System.getenv().getOrDefault(
        "MATRIXGAME_LLM_ENDPOINT",
        "http://127.0.0.1:1234/v1/chat/completions"));
String model = System.getenv().getOrDefault("MATRIXGAME_LLM_MODEL", "local-model");
Optional<String> apiKey = Optional.ofNullable(System.getenv("MATRIXGAME_LLM_API_KEY"));

var client = new OpenAiCompatibleChatClient(
        endpoint, model, Duration.ofSeconds(45), apiKey);
var answer = client.complete(List.of(
        ChatMessage.system("You are a careful Java assistant."),
        ChatMessage.user("Explain this simulation event.")));
System.out.println(answer.content());
~~~

Only send information that is appropriate for the selected endpoint. Do not send private records or credentials. Treat model output as untrusted text: review it before using it, and never execute it automatically.

## Validation

The unit tests start a local com.sun.net.httpserver.HttpServer on an ephemeral loopback port and verify request JSON, optional authentication, HTTP error handling, malformed responses, and input validation. No live model call is part of the test suite.

Related Matrixgame work: [Issue #164 — IDE-first AI Pair Programming](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/164) and [Issue #58 — Collective AI & Human Contributions](https://github.com/andreasschneider01989-source/Matrixgame-KI-Game-Kollektiv-Gamification-Ewigkeit/issues/58).
