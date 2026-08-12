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
@RequestMapping("/api/users/{userId}/history")
@CrossOrigin(origins = "*")
public class UserHistoryController {
    private static final String SESSION_USER_ID = "AUTH_USER_ID";

    private final HistoryService historyService;

    public UserHistoryController(HistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping
    public ResponseEntity<?> list(@PathVariable Long userId, HttpSession session) {
        if (!isAuthorizedUser(userId, session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Forbidden"));
        }
        try {
            List<SensorEvent> rows = historyService.listForUser(userId);
            return ResponseEntity.ok(rows.stream().map(this::toMap).toList());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<?> append(@PathVariable Long userId, @RequestBody Map<String, String> body, HttpSession session) {
        if (!isAuthorizedUser(userId, session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Forbidden"));
        }
        try {
            String eventType = body.getOrDefault("eventType", "EVENT");
            String details = body.get("details");
            String sensorName = body.get("sensorName");
            SensorEvent saved = historyService.record(userId, eventType, details, sensorName);
            return ResponseEntity.ok(toMap(saved));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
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

    private boolean isAuthorizedUser(Long userId, HttpSession session) {
        Long loggedInUserId = sessionUserId(session);
        return loggedInUserId != null && loggedInUserId.equals(userId);
    }
}
