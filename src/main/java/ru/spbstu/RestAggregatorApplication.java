package ru.spbstu;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Главный класс запуска Spring Boot. */
@SpringBootApplication
public class RestAggregatorApplication {

    static void main(String[] args) {
        SpringApplication.run(RestAggregatorApplication.class, args);
    }
}