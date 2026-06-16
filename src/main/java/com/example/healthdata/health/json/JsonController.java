package com.example.healthdata.health.json;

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
@RequestMapping("/api/json")
public class JsonController {

    private final JsonService jsonService;

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<Map<String, String>> getParsedRows() {
        log.info("GET /api/json");
        return jsonService.getParsedRows();
    }

    @GetMapping(value = "/raw", produces = MediaType.TEXT_PLAIN_VALUE)
    public String getRaw() {
        log.info("GET /api/json/raw");
        return jsonService.getRaw();
    }

    @PostMapping("/import")
    public ResponseEntity<Map<String, Object>> importToDatabase() {
        log.info("POST /api/json/import");
        int count = jsonService.importToDatabase();
        return ResponseEntity.ok(Map.of("saved", count, "message", "JSON import completed successfully"));
    }
}
