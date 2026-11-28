package ru.spbstu.service;

import org.springframework.stereotype.Component;

/** Генерирует случайный id для каждого API. */
@Component
public class IdGenerator {
    public String generate() {
        return java.util.UUID.randomUUID().toString();
    }
}