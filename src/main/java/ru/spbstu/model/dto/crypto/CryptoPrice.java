package ru.spbstu.model.dto.crypto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Полная структура для хранения информации о курсе криптовалюты. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record CryptoPrice(
        @JsonProperty("usd") Double usd,
        @JsonProperty("usd_market_cap") Double usdMarketCap,
        @JsonProperty("usd_24h_vol") Double usd24hVol,
        @JsonProperty("usd_24h_change") Double usd24hChange,
        @JsonProperty("eur") Double eur,
        @JsonProperty("eur_market_cap") Double eurMarketCap,
        @JsonProperty("eur_24h_vol") Double eur24hVol,
        @JsonProperty("eur_24h_change") Double eur24hChange,
        @JsonProperty("rub") Double rub,
        @JsonProperty("rub_market_cap") Double rubMarketCap,
        @JsonProperty("rub_24h_vol") Double rub24hVol,
        @JsonProperty("rub_24h_change") Double rub24hChange,
        @JsonProperty("btc") Double btc) {}