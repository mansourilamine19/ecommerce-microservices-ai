package com.shop.common.events;

import java.util.List;

/** Publié par order-service sur le topic "order.created". */
public record OrderCreatedEvent(Long orderId, Long userId, List<Line> lines) {

    public record Line(String sku, int quantity) {}

    public static final String TOPIC = "order.created";
}
