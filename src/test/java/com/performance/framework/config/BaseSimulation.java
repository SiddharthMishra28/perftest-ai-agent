package com.performance.framework.config;

import io.gatling.javaapi.core.Simulation;
import io.gatling.javaapi.http.HttpProtocolBuilder;
import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public abstract class BaseSimulation extends Simulation {

    private static final Logger logger = LoggerFactory.getLogger(BaseSimulation.class);

    protected final String baseUrl;
    protected final HttpProtocolBuilder httpProtocol;

    public BaseSimulation() {
        this.baseUrl = resolveBaseUrl();
        this.httpProtocol = buildHttpProtocol();
        logger.info("BaseSimulation initialized - BaseUrl: {}", baseUrl);
    }

    private String resolveBaseUrl() {
        String url = ConfigOverrides.getBaseUrl(null);
        if (url != null && !url.isBlank()) {
            return url;
        }
        url = System.getenv("PERF_TEST_BASE_URL");
        if (url == null || url.isBlank()) {
            url = System.getenv("BASE_URL");
        }
        return url != null ? url : "http://localhost:8080";
    }

    protected HttpProtocolBuilder buildHttpProtocol() {
        Map<String, String> headers = resolveHeaders();
        String userAgent = resolveUserAgent();

        HttpProtocolBuilder builder = http.baseUrl(baseUrl)
                .acceptHeader("application/json, text/plain, */*")
                .contentTypeHeader("application/json")
                .userAgentHeader(userAgent);

        for (Map.Entry<String, String> entry : headers.entrySet()) {
            builder = builder.header(entry.getKey(), entry.getValue());
        }

        return builder.connectionHeader("keep-alive")
                .acceptEncodingHeader("gzip, deflate, br");
    }

    private Map<String, String> resolveHeaders() {
        Map<String, String> headers = new HashMap<>();
        headers.put("X-Request-Id", java.util.UUID.randomUUID().toString());
        headers.put("X-Correlation-Id", java.util.UUID.randomUUID().toString());

        // CLI override takes precedence over env var
        String authToken = ConfigOverrides.getAuthToken();
        if (authToken == null || authToken.isBlank()) {
            authToken = System.getenv("AUTH_TOKEN");
        }
        if (authToken != null && !authToken.isBlank()) {
            headers.put("Authorization", "Bearer " + authToken);
        }

        return headers;
    }

    private String resolveUserAgent() {
        String userAgent = System.getenv("USER_AGENT");
        if (userAgent != null && !userAgent.isBlank()) {
            return userAgent;
        }
        return "Gatling Performance Test";
    }

    protected String getBaseUrl() {
        return baseUrl;
    }

    protected HttpProtocolBuilder getHttpProtocol() {
        return httpProtocol;
    }

    protected void logSimulationStart(String simulationName) {
        logger.info("Starting simulation: {}", simulationName);
    }

    protected void logSimulationEnd(String simulationName) {
        logger.info("Completed simulation: {}", simulationName);
    }
}
