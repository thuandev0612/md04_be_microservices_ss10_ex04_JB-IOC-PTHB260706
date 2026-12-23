package com.example.notificationservice.event;

import java.time.Instant;

public record OrderEvent(String orderId, Long medicineId, int quantity, Instant timestamp) {
}
