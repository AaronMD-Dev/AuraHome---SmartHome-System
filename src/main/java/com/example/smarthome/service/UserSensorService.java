package com.example.smarthome.service;

import com.example.smarthome.entity.User;
import com.example.smarthome.entity.UserSensor;
import com.example.smarthome.repository.UserRepository;
import com.example.smarthome.repository.UserSensorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.lang.NonNull;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class UserSensorService {

    private final UserSensorRepository sensorRepository;
    private final UserRepository userRepository;

    public UserSensorService(UserSensorRepository sensorRepository, UserRepository userRepository) {
        this.sensorRepository = sensorRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public List<UserSensor> listForUser(@NonNull Long userId) {
        userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        ensureDefaultSensorsIfEmpty(userId);
        return sensorRepository.findByUser_IdOrderByNameAsc(userId);
    }

    @Transactional
    protected void ensureDefaultSensorsIfEmpty(@NonNull Long userId) {
        if (sensorRepository.countByUser_Id(userId) > 0) {
            return;
        }
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        persistSensor(user, "Living Room", "living");
        persistSensor(user, "Bedroom", "bedroom");
        persistSensor(user, "Kitchen", "kitchen");
    }

    @Transactional
    public UserSensor addAndPair(@NonNull Long userId, String name, String zoneKey) {
        ensureDefaultSensorsIfEmpty(userId);
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Sensor name is required");
        }
        String zone = (zoneKey == null || zoneKey.isBlank()) ? "custom" : zoneKey.trim().toLowerCase().replaceAll("[^a-z0-9_-]", "");
        if (zone.isEmpty()) {
            zone = "custom";
        }
        return persistSensor(user, name.trim(), zone);
    }

    private UserSensor persistSensor(User user, String name, String zoneKey) {
        UserSensor s = new UserSensor();
        s.setUser(user);
        s.setName(name);
        s.setZoneKey(zoneKey);
        s.setEnabled(true);
        s.setPairingCode(generatePairingCode());
        s.setCreatedAt(LocalDateTime.now());
        return sensorRepository.save(s);
    }

    private String generatePairingCode() {
        for (int i = 0; i < 32; i++) {
            String code = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
            if (!sensorRepository.existsByPairingCode(code)) {
                return code;
            }
        }
        return UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }

    @Transactional
    public UserSensor setEnabled(@NonNull Long userId, @NonNull Long sensorId, boolean enabled) {
        UserSensor s = sensorRepository.findByIdAndUser_Id(sensorId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Sensor not found"));
        s.setEnabled(enabled);
        return sensorRepository.save(s);
    }
}
