package com.example.smarthome.controller;

import com.example.smarthome.entity.UserSensor;
import com.example.smarthome.service.HistoryService;
import com.example.smarthome.service.UserSensorService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/sensors")
@CrossOrigin(origins = "*")
public class SensorController {
    private static final String SESSION_USER_ID = "AUTH_USER_ID";

    private final UserSensorService sensorService;
    private final HistoryService historyService;

    public SensorController(UserSensorService sensorService, HistoryService historyService) {
        this.sensorService = sensorService;
        this.historyService = historyService;
    }

    @GetMapping("/me")
    public ResponseEntity<?> listMine(HttpSession session) {
        Long userId = sessionUserId(session);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Login required"));
        }
        return ResponseEntity.ok(sensorService.listForUser(userId).stream().map(this::toMap).toList());
    }

    @PostMapping("/me")
    public ResponseEntity<?> addMine(@RequestBody Map<String, String> body, HttpSession session) {
        Long userId = sessionUserId(session);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Login required"));
        }
        try {
            String name = body.get("name");
            String zoneKey = body.get("zoneKey");
            UserSensor s = sensorService.addAndPair(userId, name, zoneKey);
            historyService.record(userId, "SENSOR_PAIRED",
                    "Sensor added and pairing code generated: " + s.getPairingCode(), s.getName());
            return ResponseEntity.ok(toMap(s));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/me/{sensorId}/enabled")
    public ResponseEntity<?> setMineEnabled(
            @PathVariable Long sensorId,
            @RequestBody Map<String, Boolean> body,
            HttpSession session) {
        Long userId = sessionUserId(session);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Login required"));
        }
        try {
            Boolean en = body.get("enabled");
            if (en == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "enabled is required"));
            }
            UserSensor s = sensorService.setEnabled(userId, sensorId, en);
            historyService.record(userId, "SENSOR_TOGGLED",
                    en ? "Sensor monitoring enabled" : "Sensor monitoring disabled", s.getName());
            return ResponseEntity.ok(toMap(s));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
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

    private Map<String, Object> toMap(UserSensor s) {
        return Map.of(
                "id", s.getId(),
                "name", s.getName(),
                "zoneKey", s.getZoneKey(),
                "enabled", Boolean.TRUE.equals(s.getEnabled()),
                "pairingCode", s.getPairingCode(),
                "createdAt", s.getCreatedAt() != null ? s.getCreatedAt().toString() : ""
        );
    }
}
