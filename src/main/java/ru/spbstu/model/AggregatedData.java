package ru.spbstu.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Record для хранения полученных от API данных. */
public record AggregatedData(
        @JsonProperty("id") String id,
        @JsonProperty("source") String source,
        @JsonProperty("timestamp") String timestamp,
        @JsonProperty("data") Object data) {}