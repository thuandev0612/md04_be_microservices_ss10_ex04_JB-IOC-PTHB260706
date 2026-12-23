package com.example.pharmacyservice.producer;

import com.example.pharmacyservice.event.OrderEvent;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class OrderProducer {
    private static final String TOPIC = "medicine-stock-events";
    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;

    public OrderProducer(KafkaTemplate<String, OrderEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public RecordMetadata send(OrderEvent event) {
        // Các đơn cùng mã thuốc dùng chung key để Kafka chọn cùng partition.
        String key = event.medicineId().toString();
        return kafkaTemplate.send(TOPIC, key, event).join().getRecordMetadata();
    }
}
