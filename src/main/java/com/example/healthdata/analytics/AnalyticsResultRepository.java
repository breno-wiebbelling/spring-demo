package com.example.healthdata.analytics;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AnalyticsResultRepository extends JpaRepository<AnalyticsResult, Long> {
    Optional<AnalyticsResult> findByQueryName(String queryName);
}
