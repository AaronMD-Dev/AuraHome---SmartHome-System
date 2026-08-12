package com.example.smarthome.repository;

import com.example.smarthome.entity.UserSensor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserSensorRepository extends JpaRepository<UserSensor, Long> {
    long countByUser_Id(Long userId);

    List<UserSensor> findByUser_IdOrderByNameAsc(Long userId);

    Optional<UserSensor> findByIdAndUser_Id(Long sensorId, Long userId);

    boolean existsByPairingCode(String pairingCode);
}


