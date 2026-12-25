package com.shop.order.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

@Entity
@Table(name = "customer_order")
public class CustomerOrder {

    public enum Status { PENDING, CONFIRMED, REJECTED, CANCELLED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    private Status status = Status.PENDING;

    private String statusReason;

    @Column(precision = 12, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    private Instant createdAt = Instant.now();

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<OrderLine> lines = new ArrayList<>();

    protected CustomerOrder() {}

    public CustomerOrder(Long userId) {
        this.userId = userId;
    }

    public void addLine(String sku, String productName, int quantity, BigDecimal unitPrice) {
        lines.add(new OrderLine(this, sku, productName, quantity, unitPrice));
        total = total.add(unitPrice.multiply(BigDecimal.valueOf(quantity)));
    }

    public void confirm() { status = Status.CONFIRMED; }

    public void reject(String reason) {
        status = Status.REJECTED;
        statusReason = reason;
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public Status getStatus() { return status; }
    public String getStatusReason() { return statusReason; }
    public BigDecimal getTotal() { return total; }
    public Instant getCreatedAt() { return createdAt; }
    public List<OrderLine> getLines() { return lines; }
}
