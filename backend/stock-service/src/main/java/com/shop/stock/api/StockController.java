package com.shop.stock.api;

import com.shop.stock.domain.StockItem;
import com.shop.stock.domain.StockItemRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stock")
public class StockController {

    public record StockDto(String sku, int available, boolean inStock) {
        static StockDto of(StockItem i) {
            return new StockDto(i.getSku(), i.getAvailable(), i.getAvailable() > 0);
        }
    }

    public record UpdateStockRequest(int available) {}

    private final StockItemRepository repo;

    public StockController(StockItemRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/{sku}")
    public StockDto get(@PathVariable String sku) {
        return repo.findById(sku).map(StockDto::of).orElse(new StockDto(sku, 0, false));
    }

    // TODO sécurité : réserver aux ADMIN
    @PutMapping("/{sku}")
    @Transactional
    public StockDto set(@PathVariable String sku, @RequestBody UpdateStockRequest req) {
        var item = repo.findById(sku).orElseGet(() -> repo.save(new StockItem(sku, 0)));
        item.setAvailable(req.available());
        return StockDto.of(item);
    }
}
