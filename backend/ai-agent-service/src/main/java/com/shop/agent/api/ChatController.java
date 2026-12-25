package com.shop.agent.api;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.shop.agent.tools.ShoppingTools;
import com.shop.agent.tools.ShoppingTools.CartSuggestion;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class ChatController {

    public record ChatRequest(@NotBlank @Size(max = 64) String conversationId,
                              @NotBlank @Size(max = 2000) String message) {}

    public record ChatResponse(String reply, List<CartSuggestion> suggestions) {}

    private final ChatClient agent;

    public ChatController(ChatClient agent) {
        this.agent = agent;
    }

    @PostMapping("/chat")
    public ChatResponse chat(@RequestHeader("X-User-Id") Long userId, @Valid @RequestBody ChatRequest req) {
        var suggestions = new ArrayList<CartSuggestion>();
        // Mémoire cloisonnée par utilisateur : un client ne peut pas lire la conversation d'un autre.
        var conversationKey = userId + ":" + req.conversationId();

        String reply = agent.prompt()
                .user(req.message())
                .toolContext(Map.of(
                        ShoppingTools.CTX_USER_ID, userId,
                        ShoppingTools.CTX_SUGGESTIONS, suggestions))
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationKey))
                .call()
                .content();

        return new ChatResponse(reply, suggestions);
    }
}
