package ru.spbstu.model.dto.news;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/** Полная структура для хранения данных новостей. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record NewsApiResponse(
        @JsonProperty("status") String status,
        @JsonProperty("totalResults") Integer totalResults,
        @JsonProperty("articles") List<NewsArticle> articles,
        @JsonProperty("code") String code,
        @JsonProperty("message") String message) {}