package ru.spbstu.model.dto.currency;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

/** Полная структура для хранения курсов валют от Frankfurter API. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record CurrencyResponse(
        @JsonProperty("amount") Double amount,
        @JsonProperty("base") String base,
        @JsonProperty("date") String date,
        @JsonProperty("rates") Map<String, Double> rates
) {}