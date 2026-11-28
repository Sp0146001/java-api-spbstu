package ru.spbstu.model.dto.news;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Часть NewsApiResponse хранящая сведения о конкретной статье. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record NewsArticle(
        @JsonProperty("source") NewsSource source,
        @JsonProperty("author") String author,
        @JsonProperty("title") String title,
        @JsonProperty("description") String description,
        @JsonProperty("url") String url,
        @JsonProperty("urlToImage") String urlToImage,
        @JsonProperty("publishedAt") String publishedAt,
        @JsonProperty("content") String content) {}