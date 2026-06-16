package com.example.healthdata.health.xml;

import com.example.healthdata.health.HealthRecord;
import com.example.healthdata.repository.HealthRecordRepository;
import com.example.healthdata.health.HealthRecordMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;

import javax.xml.parsers.DocumentBuilderFactory;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RequiredArgsConstructor
@Service
public class XmlService {

    private final S3Client s3Client;
    private final HealthRecordRepository repository;

    @Value("${r2.bucket-name}")
    private String bucketName;

    @Value("${r2.object-key.xml}")
    private String objectKey;

    public String getRaw() {
        log.info("Fetching raw XML from R2 bucket '{}', key '{}'", bucketName, objectKey);
        try (var stream = s3Client.getObject(request())) {
            String content = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            log.info("Fetched raw XML ({} bytes)", content.length());
            return content;
        } catch (Exception e) {
            log.error("Failed to fetch XML from R2", e);
            throw new RuntimeException("Failed to fetch XML from R2", e);
        }
    }

    public List<Map<String, String>> getParsedRows() {
        log.info("Fetching and parsing XML from R2 bucket '{}', key '{}'", bucketName, objectKey);
        try (var stream = s3Client.getObject(request())) {
            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(stream);
            NodeList recordNodes = doc.getElementsByTagName("Person");
            List<Map<String, String>> rows = new ArrayList<>();
            for (int i = 0; i < recordNodes.getLength() && rows.size() < 100; i++) {
                Element el = (Element) recordNodes.item(i);
                Map<String, String> row = new LinkedHashMap<>();
                NodeList children = el.getChildNodes();
                for (int j = 0; j < children.getLength(); j++) {
                    Node child = children.item(j);
                    if (child.getNodeType() == Node.ELEMENT_NODE) {
                        row.put(child.getNodeName(), child.getTextContent().trim());
                    }
                }
                rows.add(row);
            }
            log.info("Parsed {} rows from XML", rows.size());
            return rows;
        } catch (Exception e) {
            log.error("Failed to parse XML from R2", e);
            throw new RuntimeException("Failed to parse XML from R2", e);
        }
    }

    public int importToDatabase() {
        log.info("Starting XML import from R2...");
        List<HealthRecord> records = getParsedRows().stream()
                .map(HealthRecordMapper::fromMap)
                .toList();
        log.info("About to save {} records from XML to database", records.size());

        repository.saveAll(records);
        log.info("Saved {} records from XML to database", records.size());
        return records.size();
    }

    private GetObjectRequest request() {
        return GetObjectRequest.builder().bucket(bucketName).key(objectKey).build();
    }
}
