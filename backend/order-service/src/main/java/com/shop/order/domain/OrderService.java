package com.shop.order.domain;

import java.math.BigDecimal;
import java.util.List;

import com.shop.common.events.OrderCreatedEvent;
import com.shop.common.events.StockReservationResultEvent;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderService {

    public record ItemRequest(String sku, int quantity) {}
    public record ProductView(String sku, String name, BigDecimal price) {}

    private final CustomerOrderRepository orders;
    private final RestClient productClient;
    private final KafkaTemplate<String, Object> kafka;

    public OrderService(CustomerOrderRepository orders, RestClient productClient, KafkaTemplate<String, Object> kafka) {
        this.orders = orders;
        this.productClient = productClient;
        this.kafka = kafka;
    }

    @Transactional
    public CustomerOrder place(Long userId, List<ItemRequest> items) {
        if (items == null || items.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Panier vide");
        }
        var order = new CustomerOrder(userId);
        for (var item : items) {
            if (item.quantity() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantité invalide pour " + item.sku());
            }
            // Le prix vient toujours du catalogue, jamais du client.
            var product = productClient.get().uri("/api/products/{sku}", item.sku())
                    .retrieve().body(ProductView.class);
            if (product == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Produit inconnu " + item.sku());
            }
            order.addLine(product.sku(), product.name(), item.quantity(), product.price());
        }
        var saved = orders.save(order);

        var event = new OrderCreatedEvent(saved.getId(), userId,
                saved.getLines().stream().map(l -> new OrderCreatedEvent.Line(l.getSku(), l.getQuantity())).toList());
        // Publication après commit. Pour une garantie "exactly-once" : pattern Outbox (Debezium / Spring Modulith).
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCommit() {
                kafka.send(OrderCreatedEvent.TOPIC, String.valueOf(saved.getId()), event);
            }
        });
        return saved;
    }

    @Transactional
    public void applyReservationResult(StockReservationResultEvent result) {
        orders.findById(result.orderId()).ifPresent(o -> {
            if (result.reserved()) o.confirm(); else o.reject(result.reason());
        });
    }
}
