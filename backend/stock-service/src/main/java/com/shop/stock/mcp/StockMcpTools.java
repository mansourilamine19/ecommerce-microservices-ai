package com.shop.stock.mcp;

import java.util.List;

import com.shop.stock.api.StockController.StockDto;
import com.shop.stock.domain.StockItemRepository;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

@Component
public class StockMcpTools {

    private final StockItemRepository repo;

    public StockMcpTools(StockItemRepository repo) {
        this.repo = repo;
    }

    @Tool(name = "check_availability",
          description = "Indique la quantité disponible en stock pour une liste de SKU produits.")
    public List<StockDto> checkAvailability(
            @ToolParam(description = "Liste de SKU exacts, ex. [\"SKU-LAPTOP-14\"]") List<String> skus) {
        return skus.stream()
                .map(sku -> repo.findById(sku)
                        .map(i -> new StockDto(i.getSku(), i.getAvailable(), i.getAvailable() > 0))
                        .orElse(new StockDto(sku, 0, false)))
                .toList();
    }

    @Configuration
    static class Registration {
        @Bean
        ToolCallbackProvider stockTools(StockMcpTools tools) {
            return MethodToolCallbackProvider.builder().toolObjects(tools).build();
        }
    }
}
