package com.shop.agent.config;

import com.shop.agent.tools.ShoppingTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.web.client.RestClient;

/**
 * Assemble l'agent :
 *  - LLM Claude (ChatModel auto-configuré par spring-ai-starter-model-anthropic)
 *  - prompt système versionné dans resources/prompts
 *  - outils distants MCP (catalogue, stock) découverts dynamiquement
 *  - outils locaux (commandes de l'utilisateur, suggestions de panier) qui ont besoin de l'identité
 *  - mémoire de conversation (fenêtre glissante)
 */
@Configuration
public class AgentConfig {

    @Bean
    ChatClient shoppingAgent(ChatClient.Builder builder,
                             ToolCallbackProvider mcpTools,
                             ShoppingTools shoppingTools,
                             ChatMemory chatMemory,
                             @Value("classpath:prompts/shopping-assistant.st") Resource systemPrompt) {
        return builder
                .defaultSystem(systemPrompt)
                .defaultToolCallbacks(mcpTools)
                .defaultTools(shoppingTools)
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory).build(),
                        new SimpleLoggerAdvisor())
                .build();
    }

    @Bean
    RestClient orderClient(RestClient.Builder builder, @Value("${services.order-url}") String url) {
        return builder.baseUrl(url).build();
    }
}
