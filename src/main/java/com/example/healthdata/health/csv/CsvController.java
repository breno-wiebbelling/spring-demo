package com.example.healthdata.health.csv;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/csv")
public class CsvController {

    private final CsvService csvService;

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<Map<String, String>> getParsedRows(
            @RequestParam(defaultValue = "0") int start,
            @RequestParam(defaultValue = "100") int end) {
        log.info("GET /api/csv?start={}&end={}", start, end);
        return csvService.getParsedRows(start, end);
    }

    @GetMapping(value = "/raw", produces = MediaType.TEXT_PLAIN_VALUE)
    public String getRaw() {
        log.info("GET /api/csv/raw");
        return csvService.getRaw();
    }

    @PostMapping("/import")
    public ResponseEntity<Map<String, Object>> importToDatabase(
            @RequestParam(defaultValue = "0") int start,
            @RequestParam(defaultValue = "100") int end) {
        log.info("POST /api/csv/import?start={}&end={}", start, end);
        int count = csvService.importToDatabase(start, end);
        return ResponseEntity.ok(Map.of("saved", count, "message", "CSV import completed successfully"));
    }
}
