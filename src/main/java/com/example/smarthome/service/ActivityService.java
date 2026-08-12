package com.example.smarthome.service;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ActivityService {

    // Stores the last time activity was detected
    private LocalDateTime lastActiveTime = LocalDateTime.now();

    // Called when user presses "I'm active"
    public void updateActivity() {
        lastActiveTime = LocalDateTime.now();
    }

    // Returns last activity time
    public LocalDateTime getLastActiveTime() {
        return lastActiveTime;
    }

    // Checks if user is inactive for more than X minutes
    public boolean isInactive(int minutes) {
        return lastActiveTime.isBefore(LocalDateTime.now().minusMinutes(minutes));
    }
}