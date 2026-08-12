package com.example.smarthome.scheduler;

import com.example.smarthome.service.ActivityService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class InactivityScheduler {

    private final ActivityService activityService;

    public InactivityScheduler(ActivityService activityService) {
        this.activityService = activityService;
    }

    // Runs every 30 minutes
    @Scheduled(fixedRate = 1800000)
    public void checkInactivity() {

        if (activityService.isInactive(30)) {
            System.out.println("ALERT: No movement detected for 30 minutes.");
        } else {
            System.out.println("Movement detected within the last 30 minutes.");
        }
    }
}