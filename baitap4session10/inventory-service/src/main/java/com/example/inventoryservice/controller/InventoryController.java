package com.example.inventoryservice.controller;

import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InventoryController {
    private final JdbcTemplate jdbc;

    public InventoryController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/api/v1/medicines")
    public List<Map<String, Object>> medicines() {
        return jdbc.queryForList("SELECT * FROM medicines ORDER BY id");
    }

    @GetMapping("/api/v1/orders")
    public List<Map<String, Object>> orders() {
        return jdbc.queryForList("SELECT * FROM orders ORDER BY timestamp DESC");
    }
}
