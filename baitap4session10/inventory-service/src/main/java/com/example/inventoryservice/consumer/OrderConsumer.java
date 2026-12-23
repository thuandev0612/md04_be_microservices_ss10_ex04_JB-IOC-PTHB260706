package com.example.inventoryservice.consumer;

import com.example.inventoryservice.event.OrderEvent;
import com.example.inventoryservice.service.InventoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderConsumer {
    private static final Logger log = LoggerFactory.getLogger(OrderConsumer.class);
    private final InventoryService inventory;

    public OrderConsumer(InventoryService inventory) {
        this.inventory = inventory;
    }

    @KafkaListener(topics = "medicine-stock-events")
    public void receive(OrderEvent event) {
        if (inventory.saveOrder(event)) {
            log.info("Thêm mới đơn hàng thành công! Mã đơn {}, mã thuốc {}, số lượng {}",
                    event.orderId(), event.medicineId(), event.quantity());
        } else {
            log.warn("Bỏ qua đơn {} vì trùng mã, dữ liệu không hợp lệ hoặc không đủ thuốc.", event.orderId());
        }
    }
}
