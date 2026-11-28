package ru.spbstu.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.spbstu.api.ApiClientFactory;
import ru.spbstu.io.CsvDataReader;
import ru.spbstu.io.CsvDataWriter;
import ru.spbstu.io.DataReader;
import ru.spbstu.io.DataWriter;
import ru.spbstu.io.JsonDataReader;
import ru.spbstu.io.JsonDataWriter;
import ru.spbstu.service.DataAggregatorService;
import ru.spbstu.service.IdGenerator;
import ru.spbstu.service.TimestampProvider;

/** Сборка объектов в одном месте. */
public class AppFactory {

    private static final Logger log = LoggerFactory.getLogger(AppFactory.class);

    public DataAggregatorService createAggregatorService() {
        IdGenerator idGenerator = new IdGenerator();
        TimestampProvider timestampProvider = new TimestampProvider();

        String newsApiKey = loadProperty();

        ApiClientFactory clientFactory = new ApiClientFactory(idGenerator, timestampProvider, newsApiKey);

        return new DataAggregatorService(clientFactory);
    }

    public DataWriter createWriter(String format) {
        if ("csv".equalsIgnoreCase(format)) {
            return new CsvDataWriter();
        }
        if ("json".equalsIgnoreCase(format)) {
            return new JsonDataWriter();
        }
        throw new IllegalArgumentException("Error: unsupported format: " + format);
    }

    public DataReader createReader(String filePath) {
        if (filePath.endsWith(".csv")) {
            return new CsvDataReader();
        }
        if (filePath.endsWith(".json")) {
            return new JsonDataReader();
        }
        throw new IllegalArgumentException("Error: unsupported file extension: " + filePath);
    }

    /**
     * Вспомогательный метод для чтения настроек из config.properties.
     */
    private String loadProperty() {
        Properties props = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("config.properties")) {
            if (input == null) {
                log.warn("Config file 'config.properties' not found. Using default value for '{}'", "newsapi.key");
                return "DEMO_KEY";
            }
            props.load(input);
            String value = props.getProperty("newsapi.key");
            if (value == null || value.trim().isEmpty()) {
                log.warn("Property '{}' is not set or contains placeholder text in config.properties. Using default.", "newsapi.key");
                return "DEMO_KEY";
            }
            return value;
        } catch (IOException | IllegalArgumentException e) {
            log.error("Error while loading config.properties: {}", e.getMessage());
            return "DEMO_KEY";
        }
    }
}