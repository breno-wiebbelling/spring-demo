package com.example.healthdata.health.csv;

import com.example.healthdata.health.HealthRecord;
import com.example.healthdata.repository.HealthRecordRepository;
import com.example.healthdata.health.HealthRecordMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RequiredArgsConstructor
@Service
public class CsvService {

    private final S3Client s3Client;
    private final HealthRecordRepository repository;

    @Value("${r2.bucket-name}")
    private String bucketName;

    @Value("${r2.object-key.csv}")
    private String objectKey;

    public String getRaw() {
        log.info("Fetching raw CSV from R2 bucket '{}', key '{}'", bucketName, objectKey);
        try (var stream = s3Client.getObject(request())) {
            String content = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            log.info("Fetched raw CSV ({} bytes)", content.length());
            return content;
        } catch (Exception e) {
            log.error("Failed to fetch CSV from R2", e);
            throw new RuntimeException("Failed to fetch CSV from R2", e);
        }
    }

    public List<Map<String, String>> getParsedRows() {
        log.info("Fetching and parsing CSV from R2 bucket '{}', key '{}'", bucketName, objectKey);
        try (var stream = s3Client.getObject(request());
             var reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
             var parser = CSVFormat.DEFAULT.builder()
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .build()
                     .parse(reader)) {

            List<Map<String, String>> rows = new ArrayList<>();
            List<String> headers = parser.getHeaderNames();
            for (CSVRecord record : parser) {
                if (rows.size() >= 100) break;
                Map<String, String> row = new LinkedHashMap<>();
                for (String header : headers) {
                    row.put(header, record.get(header));
                }
                rows.add(row);
            }
            log.info("Parsed {} rows from CSV", rows.size());
            return rows;
        } catch (Exception e) {
            log.error("Failed to parse CSV from R2", e);
            throw new RuntimeException("Failed to parse CSV from R2", e);
        }
    }

    public int importToDatabase() {
        log.info("Starting CSV import from R2...");
        List<HealthRecord> records = getParsedRows().stream()
                .map(HealthRecordMapper::fromMap)
                .toList();
        repository.saveAll(records);
        log.info("Saved {} records from CSV to database", records.size());
        return records.size();
    }

    private GetObjectRequest request() {
        return GetObjectRequest.builder().bucket(bucketName).key(objectKey).build();
    }
}
