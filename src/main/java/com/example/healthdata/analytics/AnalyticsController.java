package com.example.healthdata.analytics;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsResultRepository repository;

    @GetMapping
    public List<String> listAvailable() {
        return repository.findAll().stream()
                .map(AnalyticsResult::getQueryName)
                .toList();
    }

    @GetMapping(value = "/{queryName}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getResult(@PathVariable String queryName) {
        return repository.findByQueryName(queryName)
                .map(r -> ResponseEntity.ok(r.getResultJson()))
                .orElse(ResponseEntity.notFound().build());
    }
}
