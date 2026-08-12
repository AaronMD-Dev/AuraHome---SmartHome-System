package com.example.smarthome.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Maps to the {@code sensor_events} table in {@code aura_home} (per-user activity / sensor log).
 */
@Entity
@Table(name = "sensor_events")
public class SensorEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "event_type", nullable = false, length = 64)
    private String eventType;

    @Column(length = 512)
    private String details;

    @Column(name = "sensor_name", length = 128)
    private String sensorName;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public SensorEvent() {}

    public SensorEvent(User user, String eventType, String details, String sensorName) {
        this.user = user;
        this.eventType = eventType;
        this.details = details;
        this.sensorName = sensorName;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public String getSensorName() { return sensorName; }
    public void setSensorName(String sensorName) { this.sensorName = sensorName; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
