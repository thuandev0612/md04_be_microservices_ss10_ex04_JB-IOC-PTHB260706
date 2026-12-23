package com.example.notificationservice.consumer;

import com.example.notificationservice.event.OrderEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationConsumer {
    private static final Logger log = LoggerFactory.getLogger(NotificationConsumer.class);

    @KafkaListener(topics = "medicine-stock-events")
    public void receive(OrderEvent event) {
        log.info("Hóa đơn cho đơn hàng {} đã được gửi tới khách hàng", event.orderId());
    }
}
