package com.example.smarthome.controller;

import com.example.smarthome.entity.SensorEvent;
import com.example.smarthome.service.HistoryService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/history")
@CrossOrigin(origins = "*")
public class HistoryController {
    private static final String SESSION_USER_ID = "AUTH_USER_ID";

    private final HistoryService historyService;

    public HistoryController(HistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping("/me")
    public ResponseEntity<?> listMine(HttpSession session) {
        Long userId = sessionUserId(session);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Login required"));
        }
        List<SensorEvent> rows = historyService.listForUser(userId);
        return ResponseEntity.ok(rows.stream().map(this::toMap).toList());
    }

    @PostMapping("/me")
    public ResponseEntity<?> appendMine(@RequestBody Map<String, String> body, HttpSession session) {
        Long userId = sessionUserId(session);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Login required"));
        }
        String eventType = body.getOrDefault("eventType", "EVENT");
        String details = body.get("details");
        String sensorName = body.get("sensorName");
        SensorEvent saved = historyService.record(userId, eventType, details, sensorName);
        return ResponseEntity.ok(toMap(saved));
    }

    private Long sessionUserId(HttpSession session) {
        Object val = session.getAttribute(SESSION_USER_ID);
        if (val instanceof Long longVal) {
            return longVal;
        }
        if (val instanceof Number numberVal) {
            return numberVal.longValue();
        }
        return null;
    }

    private Map<String, Object> toMap(SensorEvent h) {
        return Map.of(
                "id", h.getId(),
                "eventType", h.getEventType(),
                "details", h.getDetails() != null ? h.getDetails() : "",
                "sensorName", h.getSensorName() != null ? h.getSensorName() : "",
                "createdAt", h.getCreatedAt().toString()
        );
    }
}
