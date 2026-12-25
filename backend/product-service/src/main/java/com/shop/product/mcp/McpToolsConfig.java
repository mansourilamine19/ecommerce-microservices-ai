package com.shop.product.mcp;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Enregistre les méthodes @Tool auprès du serveur MCP auto-configuré. */
@Configuration
public class McpToolsConfig {

    @Bean
    ToolCallbackProvider productTools(ProductMcpTools tools) {
        return MethodToolCallbackProvider.builder().toolObjects(tools).build();
    }
}
