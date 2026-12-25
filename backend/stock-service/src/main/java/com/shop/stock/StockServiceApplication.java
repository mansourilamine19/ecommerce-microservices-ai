package com.shop.stock;

import com.shop.stock.domain.StockItem;
import com.shop.stock.domain.StockItemRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class StockServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(StockServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner seed(StockItemRepository repo) {
        return args -> {
            if (repo.count() > 0) return;
            repo.save(new StockItem("SKU-LAPTOP-14", 12));
            repo.save(new StockItem("SKU-HEADSET-BT", 40));
            repo.save(new StockItem("SKU-MOUSE-ERGO", 3));
            repo.save(new StockItem("SKU-KETTLE-1L", 0));
            repo.save(new StockItem("SKU-BACKPACK-25", 25));
        };
    }
}
