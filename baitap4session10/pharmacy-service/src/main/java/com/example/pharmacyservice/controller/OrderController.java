package com.example.pharmacyservice.controller;

import com.example.pharmacyservice.event.OrderEvent;
import com.example.pharmacyservice.producer.OrderProducer;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletionException;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
public class OrderController {
    private final OrderProducer producer;

    public OrderController(OrderProducer producer) {
        this.producer = producer;
    }

    @PostMapping("/api/pharmacy/sell")
    public String sell(@RequestParam("medicineId") @Positive Long medicineId,
                       @RequestParam("quantity") @Positive int quantity) {
        OrderEvent event = new OrderEvent(UUID.randomUUID().toString(), medicineId, quantity, Instant.now());
        producer.send(event);
        return "Thanh toán thành công! Sự kiện đã được gửi tới Kafka.";
    }

    @PostMapping("/api/v1/pharmacy/checkout")
    public Map<String, Object> checkout(@Valid @RequestBody OrderRequest request) {
        OrderEvent event = new OrderEvent(UUID.randomUUID().toString(),
                request.medicineId(), request.quantity(), Instant.now());
        RecordMetadata metadata = producer.send(event);
        return Map.of("message", "Thanh toán thành công", "order", event,
                "partition", metadata.partition(), "offset", metadata.offset());
    }

    @ExceptionHandler({CompletionException.class, org.springframework.kafka.KafkaException.class,
            org.apache.kafka.common.KafkaException.class})
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public Map<String, String> sendFailed() {
        return Map.of("message", "Chưa xác nhận được đơn hàng với Kafka.");
    }

    public record OrderRequest(@NotNull @Positive Long medicineId, @Positive int quantity) {}
}
