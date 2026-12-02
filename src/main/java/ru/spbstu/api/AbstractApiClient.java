package ru.spbstu.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.spbstu.model.AggregatedData;
import ru.spbstu.service.IdGenerator;
import ru.spbstu.service.TimestampProvider;

public abstract class AbstractApiClient implements ApiClient {


    protected static final Logger log = LoggerFactory.getLogger(AbstractApiClient.class);
    protected static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    protected final OkHttpClient httpClient = new OkHttpClient();

    protected final IdGenerator idGenerator;
    protected final TimestampProvider timestampProvider;

    protected AbstractApiClient(IdGenerator idGenerator, TimestampProvider timestampProvider) {
        this.idGenerator = idGenerator;
        this.timestampProvider = timestampProvider;
    }

    protected Map<String, String> mergeParams(Map<String, String> params) {
        Map<String, String> allParams = new HashMap<>(getDefaultParams());
        if (params != null) {
            allParams.putAll(params);
        }
        return allParams;
    }

    protected String fetchRawJson(String url, Map<String, String> params) throws IOException {
        String paramsString = formatParams(params);
        log.info("[START] {} {}", getApiName(), paramsString);

        Request request = new Request.Builder().url(url).get().build();
        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String errorMsg = response.code() == 429 ? "429 Too Many Requests" : response.code() + " " + response.message();
                log.error("[END] {} {} ERROR: {}", getApiName(), paramsString, errorMsg);
                throw new IOException("Error: bad request in fetchRawJson: " + errorMsg);
            }

            assert response.body() != null;
            String responseBody = response.body().string();
            if (responseBody.isEmpty()) {
                log.error("[END] {} {} ERROR: empty body", getApiName(), paramsString);
                throw new IOException("Error: empty response body in fetchRawJson");
            }

            log.info("[END] {} {} OK", getApiName(), paramsString);
            return responseBody;
        } catch (IOException e) {
            if (!e.getMessage().contains("Error: bad request")) {
                log.error("[END] {} {} ERROR: {}", getApiName(), paramsString, e.getMessage());
            }
            throw e;
        }
    }

    /** Форматирует Map в строку вида "key1=value1 key2=value2" */
    private String formatParams(Map<String, String> params) {
        if (params == null || params.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (var entry : params.entrySet()) {
            if (entry.getKey().equals("apiKey")) {
                sb.append(entry.getKey()).append("=*** ");
            } else {
                sb.append(entry.getKey()).append("=").append(entry.getValue()).append(" ");
            }
        }
        return sb.toString().trim();
    }

    protected String buildUrl(String baseUrl, Map<String, String> params) {
        if (params == null || params.isEmpty()) return baseUrl;
        HttpUrl.Builder urlBuilder = Objects.requireNonNull(HttpUrl.parse(baseUrl)).newBuilder();
        for (var entry : params.entrySet()) {
            if (entry.getValue() != null && !entry.getValue().isEmpty()) {
                urlBuilder.addQueryParameter(entry.getKey(), entry.getValue());
            }
        }
        return urlBuilder.build().toString();
    }

    protected AggregatedData createAggregatedData(Object data) {
        return new AggregatedData(idGenerator.generate(), getApiName(), timestampProvider.getCurrent(), data);
    }

}