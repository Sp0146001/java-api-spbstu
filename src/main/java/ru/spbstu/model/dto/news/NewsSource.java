package ru.spbstu.model.dto.news;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Часть NewsArticle хранящая сведения о издательстве. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record NewsSource(@JsonProperty("id") String id, @JsonProperty("name") String name) {}