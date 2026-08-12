package com.example.smarthome.repository;

import com.example.smarthome.entity.SensorEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SensorEventRepository extends JpaRepository<SensorEvent, Long> {
    List<SensorEvent> findByUser_IdOrderByCreatedAtDesc(Long userId);
}
