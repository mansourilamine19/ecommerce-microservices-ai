package com.shop.product.mcp;

import java.util.List;

import com.shop.product.api.ProductDto;
import com.shop.product.domain.ProductRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

/**
 * Outils exposés aux agents IA via le protocole MCP.
 * Lecture seule : un agent ne peut pas modifier le catalogue.
 * Les descriptions sont lues par le LLM : elles doivent être précises.
 */
@Component
public class ProductMcpTools {

    private final ProductRepository repo;

    public ProductMcpTools(ProductRepository repo) {
        this.repo = repo;
    }

    @Tool(name = "search_products",
          description = "Recherche des produits du catalogue par mots-clés et/ou catégorie. "
                      + "Retourne au maximum 10 produits avec SKU, nom, description, prix (EUR) et catégorie.")
    public List<ProductDto> searchProducts(
            @ToolParam(description = "Mots-clés en langage naturel, ex. 'casque sans fil'", required = false) String query,
            @ToolParam(description = "Catégorie exacte : informatique, audio, maison, bagagerie", required = false) String category) {
        return repo.search(emptyToNull(query), emptyToNull(category), PageRequest.of(0, 10))
                .stream().map(ProductDto::of).toList();
    }

    @Tool(name = "get_product",
          description = "Retourne le détail d'un produit à partir de son SKU exact (ex. SKU-HEADSET-BT).")
    public ProductDto getProduct(@ToolParam(description = "SKU exact du produit") String sku) {
        return repo.findBySku(sku).map(ProductDto::of)
                .orElseThrow(() -> new IllegalArgumentException("Produit introuvable : " + sku));
    }

    private static String emptyToNull(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }
}
