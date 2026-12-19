# Local AI Chat

A Spring Boot chatbot using Spring AI and a local Ollama model. Open the browser interface to chat. The most recent 20 messages are included as context. Chat history lives in the browser until you refresh or select New chat.

## Requirements

- Java 17 or newer
- Maven, or the included Maven wrapper
- Ollama running locally with a chat model installed

## Run on Windows

1. Start Ollama. If it is already running, leave it running.
2. Install the default model if needed:

   ```powershell
   ollama pull llama3.2:1b
   ```

3. From this project folder, run

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

4. Open [http://localhost:8080](http://localhost:8080).

The app defaults to CPU inference because GPU execution failed on the tested machine. CPU replies can take time, especially on the first request. To use automatic GPU selection on a working GPU installation, set `$env:OLLAMA_NUM_GPU="-1"` before starting the app.

## Configuration

Set these environment variables before starting the application if needed.

| Variable | Default | Purpose |
| --- | --- | --- |
| OLLAMA_BASE_URL | http://localhost:11434 | Ollama server address |
| OLLAMA_MODEL | llama3.2:1b | Installed chat model |
| OLLAMA_NUM_GPU | 0 | GPU layers, with -1 for automatic selection |

Use `ollama list` to see installed models. The Ollama executable must be on your PATH to use its commands.

## API

Send a POST request to `/api/chat` with JSON such as

```json
{"message":"Hello","history":[]}
```

The response contains a `reply` field. Optional history entries have `role` set to `user` or `assistant` and a `content` string. The endpoint accepts at most 20 history entries.

## Tests

```powershell
.\mvnw.cmd test
```

The context test does not require a running Ollama server. Actual chat replies require a working Ollama model.

