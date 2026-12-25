package com.shop.order.api;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.shop.order.domain.CustomerOrder;
import com.shop.order.domain.CustomerOrderRepository;
import com.shop.order.domain.OrderService;
import com.shop.order.domain.OrderService.ItemRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/** Toutes les routes sont scopées à l'utilisateur fourni par le gateway (X-User-Id). */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    public record PlaceOrderRequest(@NotEmpty List<ItemRequest> items) {}
    public record LineDto(String sku, String productName, int quantity, BigDecimal unitPrice) {}
    public record OrderDto(Long id, String status, String statusReason, BigDecimal total,
                           Instant createdAt, List<LineDto> lines) {
        static OrderDto of(CustomerOrder o) {
            return new OrderDto(o.getId(), o.getStatus().name(), o.getStatusReason(), o.getTotal(), o.getCreatedAt(),
                    o.getLines().stream()
                            .map(l -> new LineDto(l.getSku(), l.getProductName(), l.getQuantity(), l.getUnitPrice()))
                            .toList());
        }
    }

    private final OrderService service;
    private final CustomerOrderRepository repo;

    public OrderController(OrderService service, CustomerOrderRepository repo) {
        this.service = service;
        this.repo = repo;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED) // la confirmation arrive de façon asynchrone (saga)
    public OrderDto place(@RequestHeader("X-User-Id") Long userId, @Valid @RequestBody PlaceOrderRequest req) {
        return OrderDto.of(service.place(userId, req.items()));
    }

    @GetMapping
    public List<OrderDto> mine(@RequestHeader("X-User-Id") Long userId) {
        return repo.findByUserIdOrderByCreatedAtDesc(userId).stream().map(OrderDto::of).toList();
    }

    @GetMapping("/{id}")
    public OrderDto one(@RequestHeader("X-User-Id") Long userId, @PathVariable Long id) {
        return repo.findByIdAndUserId(id, userId).map(OrderDto::of)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
