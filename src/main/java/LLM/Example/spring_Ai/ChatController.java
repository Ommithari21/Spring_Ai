package LLM.Example.spring_Ai;

import java.util.ArrayList;
import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class ChatController {
    private final ChatClient client;

    public ChatController(ChatClient.Builder builder) {
        this.client = builder.defaultSystem("You are a helpful, friendly chatbot. Answer the user's questions clearly.").build();
    }

    public record Turn(String role, String content) {}
    public record ChatRequest(String message, List<Turn> history) {}
    public record ChatResponse(String reply) {}

    @PostMapping("/api/chat")
    public ChatResponse chat(@RequestBody ChatRequest request) {
        if (request == null || request.message() == null || request.message().isBlank()
                || request.message().length() > 8000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Message must contain 1–8000 characters.");
        }
        List<Message> messages = new ArrayList<>();
        if (request.history() != null) {
            if (request.history().size() > 20) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "History is limited to 20 messages.");
            }
            for (Turn turn : request.history()) {
                if (turn == null || turn.content() == null || turn.content().isBlank() || turn.content().length() > 16000) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid history message.");
                }
                if ("user".equals(turn.role())) {
                    messages.add(new UserMessage(turn.content()));
                } else if ("assistant".equals(turn.role())) {
                    messages.add(new AssistantMessage(turn.content()));
                } else {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid history role.");
                }
            }
        }
        messages.add(new UserMessage(request.message()));
        try {
            String reply = client.prompt().messages(messages).call().content();
            if (reply == null || reply.isBlank()) {
                throw new IllegalStateException("Empty model response");
            }
            return new ChatResponse(reply);
        } catch (RuntimeException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Could not get a response from Ollama. Check the server and model.", ex);
        }
    }
}

