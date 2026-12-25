package com.shop.order.messaging;

import com.shop.common.events.StockReservationResultEvent;
import com.shop.order.domain.OrderService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class StockEventsListener {

    private final OrderService orderService;

    public StockEventsListener(OrderService orderService) {
        this.orderService = orderService;
    }

    @KafkaListener(topics = StockReservationResultEvent.TOPIC, groupId = "order-service")
    public void onReservationResult(StockReservationResultEvent event) {
        orderService.applyReservationResult(event);
    }
}
