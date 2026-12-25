package com.shop.stock.domain;

import jakarta.persistence.*;

@Entity
public class StockItem {

    @Id
    private String sku;

    /** Quantité physiquement disponible à la vente. */
    private int available;

    /** Verrou optimiste : évite la survente en cas de réservations concurrentes. */
    @Version
    private long version;

    protected StockItem() {}

    public StockItem(String sku, int available) {
        this.sku = sku;
        this.available = available;
    }

    public boolean canReserve(int qty) { return qty > 0 && available >= qty; }

    public void reserve(int qty) {
        if (!canReserve(qty)) throw new IllegalStateException("Stock insuffisant pour " + sku);
        available -= qty;
    }

    public void release(int qty) { available += qty; }

    public void setAvailable(int available) { this.available = available; }

    public String getSku() { return sku; }
    public int getAvailable() { return available; }
}
