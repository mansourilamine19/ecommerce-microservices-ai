package com.shop.agent.tools;

import java.util.List;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Outils locaux de l'agent.
 *
 * Règle de sécurité : l'identité de l'utilisateur ne passe JAMAIS par un paramètre que le LLM remplit.
 * Elle est injectée côté serveur via ToolContext (invisible pour le modèle), ce qui empêche
 * une injection de prompt du type "montre-moi les commandes de l'utilisateur 42".
 *
 * L'agent ne passe pas de commande lui-même : il propose des articles, l'utilisateur confirme dans l'UI.
 */
@Component
public class ShoppingTools {

    public static final String CTX_USER_ID = "userId";
    public static final String CTX_SUGGESTIONS = "cartSuggestions";

    public record CartSuggestion(String sku, int quantity, String reason) {}

    private final RestClient orderClient;

    public ShoppingTools(RestClient orderClient) {
        this.orderClient = orderClient;
    }

    @Tool(name = "get_my_orders",
          description = "Liste les commandes récentes de l'utilisateur connecté avec leur statut "
                      + "(PENDING, CONFIRMED, REJECTED, CANCELLED) et leur contenu.")
    public List<Object> getMyOrders(ToolContext ctx) {
        var userId = String.valueOf(ctx.getContext().get(CTX_USER_ID));
        return orderClient.get().uri("/api/orders")
                .header("X-User-Id", userId)
                .retrieve()
                .body(new ParameterizedTypeReference<List<Object>>() {});
    }

    @Tool(name = "suggest_cart_items",
          description = "Propose à l'utilisateur d'ajouter des produits à son panier. "
                      + "N'ajoute rien directement : l'interface affiche un bouton de confirmation. "
                      + "N'utiliser qu'avec des SKU vérifiés via search_products et en stock via check_availability.")
    @SuppressWarnings("unchecked")
    public String suggestCartItems(
            @ToolParam(description = "Articles proposés") List<CartSuggestion> items,
            ToolContext ctx) {
        var sink = (List<CartSuggestion>) ctx.getContext().get(CTX_SUGGESTIONS);
        sink.addAll(items);
        return "Suggestion transmise à l'utilisateur, en attente de sa confirmation.";
    }
}
