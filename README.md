# Health Data Pipeline

A Spring Boot + Apache Spark pipeline that ingests health datasets stored in cloud object storage, transforms unstructured/semi-structured files (CSV, JSON, XML) into structured relational records, and runs distributed analytics on the resulting data.

## What it does

1. **Ingests** raw health files (CSV, JSON, XML) from Cloudflare R2 / Amazon S3-compatible storage.
2. **Parses & maps** each format into a unified `HealthRecord` schema and persists it to PostgreSQL.
3. **Analyzes** the structured data with Apache Spark jobs — producing aggregations such as BMI by country, stress by occupation, sleep quality by gender, obesity risk profiles, and healthiest-country rankings.
4. **Exposes** REST endpoints for triggering ingestion and querying analytics results.

## Main Technologies

| Layer | Technology |
|---|---|
| API & ingestion | Java 21, Spring Boot 3 |
| Distributed analytics | Apache Spark (local mode) |
| Cloud file storage | Cloudflare R2 (S3-compatible) |
| Relational database | PostgreSQL (Neon — hosted on AWS) |
| Build tool | Gradle |

## Project Structure

```
src/                   # Spring Boot app — REST controllers, parsers, JPA repository
spark-analytics/       # Standalone Spark job — reads DB, computes aggregations, writes results back
```

## Running

**Spring Boot app**
```bash
./gradlew bootRun
```

**Spark analytics job**
```bash
./gradlew :spark-analytics:run
```
