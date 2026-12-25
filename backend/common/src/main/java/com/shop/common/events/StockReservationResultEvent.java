package com.shop.common.events;

/** Publié par stock-service sur le topic "stock.reservation-result" (saga chorégraphiée). */
public record StockReservationResultEvent(Long orderId, boolean reserved, String reason) {

    public static final String TOPIC = "stock.reservation-result";
}
