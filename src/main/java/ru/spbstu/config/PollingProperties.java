package ru.spbstu.config;

import java.util.List;
import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/** Настройки планировщика из application.yml. */
@Component
@ConfigurationProperties(prefix = "app.polling")
public class PollingProperties {
    private int n;
    private int t;
    private List<TaskConfig> tasks;

    public int getN() { return n; }
    public void setN(int n) { this.n = n; }

    public int getT() { return t; }
    public void setT(int t) { this.t = t; }

    public List<TaskConfig> getTasks() { return tasks; }
    public void setTasks(List<TaskConfig> tasks) { this.tasks = tasks; }

    /** Конфигурация одной задачи (API + параметры). */
    public static class TaskConfig {
        private String api;
        private Map<String, String> params;

        public String getApi() { return api; }
        public void setApi(String api) { this.api = api; }

        public Map<String, String> getParams() { return params; }
        public void setParams(Map<String, String> params) { this.params = params; }
    }
}