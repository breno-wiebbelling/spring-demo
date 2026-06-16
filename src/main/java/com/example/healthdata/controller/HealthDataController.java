package com.example.healthdata.controller;

import com.example.healthdata.service.R2DataService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/health-data")
public class HealthDataController {

    private final R2DataService r2DataService;

    public HealthDataController(R2DataService r2DataService) {
        this.r2DataService = r2DataService;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<Map<String, String>> getHealthData() {
        return r2DataService.getParsedRows();
    }

    @GetMapping(value = "/raw", produces = MediaType.TEXT_PLAIN_VALUE)
    public String getRawCsv() {
        return r2DataService.getRawCsv();
    }
}
