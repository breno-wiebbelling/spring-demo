package com.example.healthdata.health.json;

import com.example.healthdata.health.HealthRecord;
import com.example.healthdata.repository.HealthRecordRepository;
import com.example.healthdata.health.HealthRecordMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RequiredArgsConstructor
@Service
public class JsonService {

    private final S3Client s3Client;
    private final HealthRecordRepository repository;
    private final ObjectMapper objectMapper;

    @Value("${r2.bucket-name}")
    private String bucketName;

    @Value("${r2.object-key.json}")
    private String objectKey;

    public String getRaw() {
        log.info("Fetching raw JSON from R2 bucket '{}', key '{}'", bucketName, objectKey);
        try (var stream = s3Client.getObject(request())) {
            String content = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            log.info("Fetched raw JSON ({} bytes)", content.length());
            return content;
        } catch (Exception e) {
            log.error("Failed to fetch JSON from R2", e);
            throw new RuntimeException("Failed to fetch JSON from R2", e);
        }
    }

    public List<Map<String, String>> getParsedRows() {
        log.info("Fetching and parsing JSON from R2 bucket '{}', key '{}'", bucketName, objectKey);
        try (var stream = s3Client.getObject(request())) {
            List<Map<String, Object>> data = objectMapper.readValue(stream, new TypeReference<>() {});
            List<Map<String, String>> rows = new ArrayList<>();
            for (Map<String, Object> item : data) {
                if (rows.size() >= 100) break;
                Map<String, String> row = new LinkedHashMap<>();
                item.forEach((k, v) -> row.put(k, v != null ? v.toString() : null));
                rows.add(row);
            }
            log.info("Parsed {} rows from JSON", rows.size());
            return rows;
        } catch (Exception e) {
            log.error("Failed to parse JSON from R2", e);
            throw new RuntimeException("Failed to parse JSON from R2", e);
        }
    }

    public int importToDatabase() {
        log.info("Starting JSON import from R2...");
        List<HealthRecord> records = getParsedRows().stream()
                .map(HealthRecordMapper::fromMap)
                .toList();
        repository.saveAll(records);
        log.info("Saved {} records from JSON to database", records.size());
        return records.size();
    }

    private GetObjectRequest request() {
        return GetObjectRequest.builder().bucket(bucketName).key(objectKey).build();
    }
}
