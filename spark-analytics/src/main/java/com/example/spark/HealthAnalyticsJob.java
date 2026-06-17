package com.example.spark;

import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.Properties;

import static org.apache.spark.sql.functions.*;

public class HealthAnalyticsJob {

    private static final Properties PROPS = loadProps();

    private static Properties loadProps() {
        Properties props = new Properties();
        try (var stream = HealthAnalyticsJob.class.getClassLoader().getResourceAsStream("spark.properties")) {
            props.load(stream);
        } catch (Exception e) {
            throw new RuntimeException("Could not load spark.properties", e);
        }
        return props;
    }

    private static String url()      { return PROPS.getProperty("db.url"); }
    private static String user()     { return PROPS.getProperty("db.user"); }
    private static String password() { return PROPS.getProperty("db.password"); }

    public static void main(String[] args) throws Exception {

        ensureTable();

        SparkSession spark = SparkSession.builder()
                .appName("HealthAnalyticsJob")
                .master("local[*]")
                .config("spark.ui.enabled", "false")
                .getOrCreate();

        spark.sparkContext().setLogLevel("WARN");

        Dataset<Row> df = spark.read()
                .format("jdbc")
                .option("url", url())
                .option("dbtable", "health_record")
                .option("user", user())
                .option("password", password())
                .option("driver", "org.postgresql.Driver")
                .load();

        df.cache();
        System.out.println("\n=== Dataset loaded: " + df.count() + " records ===\n");

        save("bmi-by-country",
                df.groupBy("country")
                        .agg(
                                round(avg("bmi"), 2).alias("avg_bmi"),
                                count("*").alias("record_count")
                        )
                        .orderBy(col("avg_bmi").desc())
                        .limit(15));

        save("stress-by-occupation",
                df.groupBy("occupation")
                        .agg(
                                round(avg("stress_level"), 2).alias("avg_stress"),
                                round(avg("working_hours_per_day"), 2).alias("avg_working_hours"),
                                count("*").alias("count")
                        )
                        .orderBy(col("avg_stress").desc()));

        save("sleep-by-gender",
                df.groupBy("gender")
                        .agg(
                                round(avg("sleep_quality_score"), 2).alias("avg_sleep_quality"),
                                round(avg("sleep_duration_hours"), 2).alias("avg_sleep_duration_hours"),
                                round(avg("number_of_night_awakenings"), 2).alias("avg_night_awakenings"),
                                count("*").alias("count")
                        )
                        .orderBy(col("avg_sleep_quality").desc()));

        save("wellness-distribution",
                df.groupBy("wellness_category")
                        .agg(
                                count("*").alias("count"),
                                round(avg("health_score"), 2).alias("avg_health_score")
                        )
                        .orderBy(col("count").desc()));

        save("obesity-risk-profile",
                df.groupBy("obesity_risk")
                        .agg(
                                round(avg("bmi"), 2).alias("avg_bmi"),
                                round(avg("cholesterol_level"), 2).alias("avg_cholesterol"),
                                round(avg("exercise_frequency_per_week"), 2).alias("avg_exercise_per_week"),
                                round(avg("daily_steps"), 0).alias("avg_daily_steps"),
                                count("*").alias("count")
                        )
                        .orderBy(col("avg_bmi").desc()));

        save("healthiest-countries",
                df.groupBy("country")
                        .agg(
                                round(avg("health_score"), 2).alias("avg_health_score"),
                                round(avg("healthy_aging_score"), 2).alias("avg_aging_score"),
                                round(avg("life_satisfaction_score"), 2).alias("avg_life_satisfaction"),
                                count("*").alias("count")
                        )
                        .filter(col("count").gt(5))
                        .orderBy(col("avg_health_score").desc())
                        .limit(20));

        spark.stop();
        System.out.println("\n=== HealthAnalyticsJob complete — results saved to analytics_result ===");
    }

    private static void save(String queryName, Dataset<Row> df) throws SQLException {
        java.util.List<String> rows = df.toJSON().collectAsList();
        String json = "[" + String.join(",", rows) + "]";

        String sql = """
                INSERT INTO analytics_result (query_name, result_json, computed_at)
                VALUES (?, ?, ?)
                ON CONFLICT (query_name)
                DO UPDATE SET result_json = EXCLUDED.result_json, computed_at = EXCLUDED.computed_at
                """;

        try (Connection conn = DriverManager.getConnection(url(), user(), password());
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, queryName);
            ps.setString(2, json);
            ps.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
            ps.executeUpdate();
        }
        System.out.println("Saved: " + queryName + " (" + rows.size() + " rows)");
    }

    private static void ensureTable() throws SQLException {
        String ddl = """
                CREATE TABLE IF NOT EXISTS analytics_result (
                    id         BIGSERIAL PRIMARY KEY,
                    query_name VARCHAR(100) UNIQUE NOT NULL,
                    result_json TEXT NOT NULL,
                    computed_at TIMESTAMP NOT NULL
                )
                """;
        try (Connection conn = DriverManager.getConnection(url(), user(), password());
             Statement stmt = conn.createStatement()) {
            stmt.execute(ddl);
        }
    }
}
