package com.shop.stock.domain;

import java.util.HashMap;
import java.util.List;

import com.shop.common.events.OrderCreatedEvent;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReservationService {

    private final StockItemRepository repo;

    public ReservationService(StockItemRepository repo) {
        this.repo = repo;
    }

    /** Tout ou rien : si une ligne manque, aucune quantité n'est réservée. */
    @Transactional
    public void reserveAll(List<OrderCreatedEvent.Line> lines) {
        var items = new HashMap<String, StockItem>();
        for (var line : lines) {
            var item = repo.findById(line.sku())
                    .orElseThrow(() -> new IllegalStateException("SKU inconnu : " + line.sku()));
            if (!item.canReserve(line.quantity())) {
                throw new IllegalStateException("Stock insuffisant pour " + line.sku());
            }
            items.put(line.sku(), item);
        }
        lines.forEach(l -> items.get(l.sku()).reserve(l.quantity()));
    }
}
