package com.example.smarthome.controller;

import com.example.smarthome.service.ActivityService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ActivityController {

    private final ActivityService activityService;

    public ActivityController(ActivityService activityService) {
        this.activityService = activityService;
    }

    // Endpoint to simulate movement
    @PostMapping("/activity")
    public String updateActivity() {
        activityService.updateActivity();
        return "Activity recorded";
    }

    // Endpoint to check status
    @GetMapping("/status")
    public String getStatus() {
        boolean inactive = activityService.isInactive(1); // 1 min for testing

        if (inactive) {
            return "⚠️ ALERT: No activity detected!";
        } else {
            return "✅ User is active";
        }
    }
}