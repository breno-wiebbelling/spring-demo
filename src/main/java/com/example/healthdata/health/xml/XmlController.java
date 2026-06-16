package com.example.healthdata.health.xml;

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
@RequestMapping("/api/xml")
public class XmlController {

    private final XmlService xmlService;

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<Map<String, String>> getParsedRows() {
        log.info("GET /api/xml");
        return xmlService.getParsedRows();
    }

    @GetMapping(value = "/raw", produces = MediaType.TEXT_PLAIN_VALUE)
    public String getRaw() {
        log.info("GET /api/xml/raw");
        return xmlService.getRaw();
    }

    @PostMapping("/import")
    public ResponseEntity<Map<String, Object>> importToDatabase() {
        log.info("POST /api/xml/import");
        int count = xmlService.importToDatabase();
        return ResponseEntity.ok(Map.of("saved", count, "message", "XML import completed successfully"));
    }
}
