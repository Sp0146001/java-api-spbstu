package ru.spbstu.service;

/** Генерирует случайный id для каждого API. */
public class IdGenerator {
    public String generate() {
        return java.util.UUID.randomUUID().toString();
    }
}