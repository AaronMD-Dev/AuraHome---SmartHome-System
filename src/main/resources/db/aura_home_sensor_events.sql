-- Expected shape for JPA entity SensorEvent (table sensor_events).
-- If your table already exists with different column names, rename columns or add @Column(name = "...") on SensorEvent.java.
-- With spring.jpa.hibernate.ddl-auto=update, Hibernate can add missing columns to an existing table.

CREATE TABLE IF NOT EXISTS sensor_events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    event_type VARCHAR(64) NOT NULL,
    details VARCHAR(512) NULL,
    sensor_name VARCHAR(128) NULL,
    created_at DATETIME NOT NULL,
    INDEX idx_sensor_events_user_id (user_id),
    CONSTRAINT fk_sensor_events_user FOREIGN KEY (user_id) REFERENCES users (id)
        ON DELETE CASCADE
);
