package ru.spbstu.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.spbstu.io.CsvDataReader;
import ru.spbstu.io.CsvDataWriter;
import ru.spbstu.io.DataReader;
import ru.spbstu.io.DataWriter;
import ru.spbstu.io.JsonDataReader;
import ru.spbstu.io.JsonDataWriter;

/** Spring-конфигурация для внедрения зависимостей. */
@Configuration
public class AppConfig {

    @Value("${app.polling.format}")
    private String format;

    @Bean
    public DataWriter dataWriter() {
        if ("csv".equalsIgnoreCase(format)) {
            return new CsvDataWriter();
        }
        return new JsonDataWriter();
    }

    @Bean
    public DataReader dataReader() {
        if ("csv".equalsIgnoreCase(format)) {
            return new CsvDataReader();
        }
        return new JsonDataReader();
    }
}