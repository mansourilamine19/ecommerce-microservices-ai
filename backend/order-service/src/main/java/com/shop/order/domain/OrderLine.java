package com.shop.order.domain;

import java.math.BigDecimal;
import jakarta.persistence.*;

@Entity
public class OrderLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private CustomerOrder order;

    private String sku;
    private String productName;
    private int quantity;

    /** Prix figé au moment de la commande (source : product-service). */
    @Column(precision = 12, scale = 2)
    private BigDecimal unitPrice;

    protected OrderLine() {}

    OrderLine(CustomerOrder order, String sku, String productName, int quantity, BigDecimal unitPrice) {
        this.order = order;
        this.sku = sku;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public String getSku() { return sku; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
}
