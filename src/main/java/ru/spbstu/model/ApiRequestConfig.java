package ru.spbstu.model;

import java.util.Map;

/** Рекорд для АПИ и его параметров. */
public record ApiRequestConfig(String apiName, Map<String, String> params) {}