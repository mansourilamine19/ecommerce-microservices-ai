package com.shop.stock.messaging;

import com.shop.common.events.OrderCreatedEvent;
import com.shop.common.events.StockReservationResultEvent;
import com.shop.stock.domain.ReservationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/** Étape "réservation" de la saga commande. */
@Component
public class OrderEventsListener {

    private static final Logger log = LoggerFactory.getLogger(OrderEventsListener.class);

    private final ReservationService reservations;
    private final KafkaTemplate<String, Object> kafka;

    public OrderEventsListener(ReservationService reservations, KafkaTemplate<String, Object> kafka) {
        this.reservations = reservations;
        this.kafka = kafka;
    }

    @KafkaListener(topics = OrderCreatedEvent.TOPIC, groupId = "stock-service")
    public void onOrderCreated(OrderCreatedEvent event) {
        StockReservationResultEvent result;
        try {
            reservations.reserveAll(event.lines());
            result = new StockReservationResultEvent(event.orderId(), true, null);
        } catch (RuntimeException e) {
            log.warn("Réservation refusée pour la commande {} : {}", event.orderId(), e.getMessage());
            result = new StockReservationResultEvent(event.orderId(), false, e.getMessage());
        }
        kafka.send(StockReservationResultEvent.TOPIC, String.valueOf(event.orderId()), result);
    }
}
