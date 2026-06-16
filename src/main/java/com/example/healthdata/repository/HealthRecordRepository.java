package com.example.healthdata.repository;

import com.example.healthdata.health.HealthRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HealthRecordRepository extends JpaRepository<HealthRecord, String> {
}
