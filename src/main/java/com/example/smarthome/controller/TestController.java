package com.example.smarthome.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class TestController {

    @GetMapping("/")
    public String home() {
        return "forward:/LoginPage.html";
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        return "forward:/Dashboard.html";
    }

    @GetMapping("/login")
    public String login() {
        return "forward:/LoginPage.html";
    }

    @GetMapping("/history")
    public String history() {
        return "forward:/history.html";
    }

    @GetMapping("/settings")
    public String settings() {
        return "forward:/settings.html";
    }

    @GetMapping("/health")
    @ResponseBody
    public String health() {
        return "Application is healthy!";
    }
}