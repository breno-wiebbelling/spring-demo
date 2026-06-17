package com.example.healthdata.analytics;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "analytics_result")
@Getter
@Setter
@NoArgsConstructor
public class AnalyticsResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String queryName;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String resultJson;

    private LocalDateTime computedAt;
}
