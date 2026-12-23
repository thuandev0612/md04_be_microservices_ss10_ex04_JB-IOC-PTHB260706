package com.example.inventoryservice.service;

import com.example.inventoryservice.event.OrderEvent;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService {
    private final JdbcTemplate jdbc;

    public InventoryService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional
    public boolean saveOrder(OrderEvent event) {
        if (event.quantity() <= 0 || event.orderId() == null || event.orderId().isBlank()
                || event.medicineId() == null || event.timestamp() == null) {
            return false;
        }

        // Khóa dòng thuốc đến khi lưu đơn và trừ tồn xong.
        List<BigDecimal> prices = jdbc.queryForList(
                "SELECT price FROM medicines WHERE id = ? AND stock >= ? FOR UPDATE",
                BigDecimal.class, event.medicineId(), event.quantity());
        if (prices.isEmpty()) return false;

        BigDecimal price = prices.get(0);
        int inserted = jdbc.update("""
                INSERT INTO orders (id, medicine_id, price_sell, quantity, timestamp, total_amount)
                VALUES (?, ?, ?, ?, ?, ?)
                ON CONFLICT (id) DO NOTHING
                """, event.orderId(), event.medicineId(), price, event.quantity(),
                Timestamp.from(event.timestamp()), price.multiply(BigDecimal.valueOf(event.quantity())));
        if (inserted == 0) return false;

        jdbc.update("UPDATE medicines SET stock = stock - ? WHERE id = ?",
                event.quantity(), event.medicineId());
        return true;
    }
}
