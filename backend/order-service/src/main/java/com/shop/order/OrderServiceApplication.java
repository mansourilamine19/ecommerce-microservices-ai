package com.shop.order;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestClient;

@SpringBootApplication
public class OrderServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }

    /** Appel direct service-à-service (réseau interne). Ajouter Resilience4j pour retry/circuit breaker. */
    @Bean
    RestClient productClient(RestClient.Builder builder, @Value("${services.product-url}") String url) {
        return builder.baseUrl(url).build();
    }
}
