package com.shop.product;

import java.math.BigDecimal;

import com.shop.product.domain.Product;
import com.shop.product.domain.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ProductServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductServiceApplication.class, args);
    }

    /** Jeu de données de démo (mêmes SKU que stock-service). */
    @Bean
    CommandLineRunner seed(ProductRepository repo) {
        return args -> {
            if (repo.count() > 0) return;
            repo.save(new Product("SKU-LAPTOP-14", "Ordinateur portable 14\"", "Ultrabook 16 Go RAM, SSD 512 Go", new BigDecimal("1199.00"), "informatique"));
            repo.save(new Product("SKU-HEADSET-BT", "Casque Bluetooth", "Réduction de bruit active, 30 h d'autonomie", new BigDecimal("149.90"), "audio"));
            repo.save(new Product("SKU-MOUSE-ERGO", "Souris ergonomique", "Souris verticale sans fil", new BigDecimal("49.90"), "informatique"));
            repo.save(new Product("SKU-KETTLE-1L", "Bouilloire 1 L", "Inox, arrêt automatique", new BigDecimal("39.00"), "maison"));
            repo.save(new Product("SKU-BACKPACK-25", "Sac à dos 25 L", "Compartiment ordinateur 15\", imperméable", new BigDecimal("69.00"), "bagagerie"));
        };
    }
}
