package com.example.smarthome.service;

import com.example.smarthome.entity.SensorEvent;
import com.example.smarthome.entity.User;
import com.example.smarthome.repository.SensorEventRepository;
import com.example.smarthome.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.lang.NonNull;

import java.util.List;

@Service
public class HistoryService {

    private final SensorEventRepository eventRepository;
    private final UserRepository userRepository;

    public HistoryService(SensorEventRepository eventRepository, UserRepository userRepository) {
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<SensorEvent> listForUser(@NonNull Long userId) {
        userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        return eventRepository.findByUser_IdOrderByCreatedAtDesc(userId);
    }

    @Transactional
    public SensorEvent record(@NonNull Long userId, String eventType, String details, String sensorName) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        SensorEvent row = new SensorEvent(user, eventType, details, sensorName);
        return eventRepository.save(row);
    }
}
