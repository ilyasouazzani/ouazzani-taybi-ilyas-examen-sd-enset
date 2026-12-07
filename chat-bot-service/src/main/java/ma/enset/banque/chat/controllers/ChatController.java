package ma.enset.banque.chat.controllers;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {
    private final ChatClient assistant;
    private final boolean apiConfigured;

    public ChatController(ChatClient.Builder builder, ToolCallbackProvider tools,
                          @Value("${spring.ai.openai.api-key}") String apiKey) {
        apiConfigured = !apiKey.isBlank() && !apiKey.equals("local-api-key-not-configured");
        assistant = builder
                .defaultSystem("Tu es un assistant bancaire de démonstration. Réponds en français. "
                        + "Consulte les outils pour toute question sur les bénéficiaires ou les virements. "
                        + "Rapporte fidèlement leurs résultats. Tes outils sont en lecture seule.")
                .defaultToolCallbacks(tools)
                .build();
    }

    @PostMapping
    public ResponseEntity<?> ask(@Valid @RequestBody Question question) {
        if (!apiConfigured) {
            return ResponseEntity.status(503)
                    .body(Map.of("message", "Configurez la clé API OpenAI pour activer l’assistant."));
        }
        return ResponseEntity.ok(new Answer(assistant.prompt().user(question.message()).call().content()));
    }

    public record Question(@NotBlank @Size(max = 1000) String message) {}
    public record Answer(String answer) {}
}
