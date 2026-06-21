package com.performance.framework.simulation;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.performance.framework.config.LifecycleConfig;
import com.performance.framework.config.LifecycleConfig.Extractor;
import com.performance.framework.config.LifecycleConfig.HookRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class LifecycleExecutor {

    private static final Logger logger = LoggerFactory.getLogger(LifecycleExecutor.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final Pattern VARIABLE_PATTERN = Pattern.compile("\\$\\{(\\w+)}");

    private final HttpClient httpClient;
    private final Map<String, String> sharedContext;

    public LifecycleExecutor() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .build();
        this.sharedContext = new HashMap<>();
    }

    public void executeBeforeSuite(List<HookRequest> hooks, String baseUrl) {
        if (hooks == null || hooks.isEmpty()) {
            logger.info("No beforeSuite hooks configured");
            return;
        }

        logger.info("Executing {} beforeSuite hook(s)", hooks.size());

        for (HookRequest hook : hooks) {
            executeHook(hook, baseUrl, "beforeSuite");
        }
    }

    public void executeAfterSuite(List<HookRequest> hooks, String baseUrl) {
        if (hooks == null || hooks.isEmpty()) {
            logger.info("No afterSuite hooks configured");
            return;
        }

        logger.info("Executing {} afterSuite hook(s)", hooks.size());

        for (HookRequest hook : hooks) {
            executeHook(hook, baseUrl, "afterSuite");
        }
    }

    private void executeHook(HookRequest hook, String baseUrl, String phase) {
        String hookName = hook.getName() != null ? hook.getName() : hook.getMethod() + " " + hook.getUrl();
        logger.info("[{}] Executing hook: {}", phase, hookName);

        int maxAttempts = hook.getRetryCount() + 1;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                Map<String, String> result = executeHttpRequest(hook, baseUrl);
                processExtractors(hook, result);
                storeResult(hook, result);
                logger.info("[{}] Hook '{}' completed successfully", phase, hookName);
                return;
            } catch (Exception e) {
                if (attempt < maxAttempts) {
                    logger.warn("[{}] Hook '{}' failed (attempt {}/{}), retrying in {}ms: {}",
                            phase, hookName, attempt, maxAttempts, hook.getRetryDelayMs(), e.getMessage());
                    try {
                        Thread.sleep(hook.getRetryDelayMs());
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException("Interrupted during retry", ie);
                    }
                } else if (hook.isOptional()) {
                    logger.warn("[{}] Optional hook '{}' failed after {} attempts, continuing: {}",
                            phase, hookName, maxAttempts, e.getMessage());
                    return;
                } else {
                    throw new RuntimeException("Hook '" + hookName + "' failed after " + maxAttempts + " attempts", e);
                }
            }
        }
    }

    private Map<String, String> executeHttpRequest(HookRequest hook, String baseUrl) throws Exception {
        String url = interpolateVariables(hook.getUrl(), baseUrl);

        if (hook.getQueryParameters() != null) {
            StringBuilder queryString = new StringBuilder(url.contains("?") ? "&" : "?");
            for (Map.Entry<String, String> param : hook.getQueryParameters().entrySet()) {
                if (queryString.length() > 1) queryString.append("&");
                queryString.append(param.getKey()).append("=").append(interpolateVariables(param.getValue(), baseUrl));
            }
            url += queryString.toString();
        }

        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(30));

        // Set headers
        if (hook.getHeaders() != null) {
            for (Map.Entry<String, String> header : hook.getHeaders().entrySet()) {
                requestBuilder.header(header.getKey(), interpolateVariables(header.getValue(), baseUrl));
            }
        }

        // Set method and body
        String method = hook.getMethod().toUpperCase();
        switch (method) {
            case "GET":
                requestBuilder.GET();
                break;
            case "POST":
                String postBody = hook.getBody() != null ? interpolateVariables(hook.getBody(), baseUrl) : "";
                requestBuilder.POST(HttpRequest.BodyPublishers.ofString(postBody));
                break;
            case "PUT":
                String putBody = hook.getBody() != null ? interpolateVariables(hook.getBody(), baseUrl) : "";
                requestBuilder.PUT(HttpRequest.BodyPublishers.ofString(putBody));
                break;
            case "DELETE":
                requestBuilder.DELETE();
                break;
            case "PATCH":
                String patchBody = hook.getBody() != null ? interpolateVariables(hook.getBody(), baseUrl) : "";
                requestBuilder.method("PATCH", HttpRequest.BodyPublishers.ofString(patchBody));
                break;
            default:
                throw new IllegalArgumentException("Unsupported HTTP method: " + method);
        }

        HttpResponse<String> response = httpClient.send(requestBuilder.build(), HttpResponse.BodyHandlers.ofString());

        Map<String, String> result = new HashMap<>();
        result.put("statusCode", String.valueOf(response.statusCode()));
        result.put("body", response.body());

        // Extract response headers
        response.headers().map().forEach((key, values) -> {
            if (!values.isEmpty()) {
                result.put("header." + key, values.get(0));
            }
        });

        if (response.statusCode() >= 400) {
            throw new RuntimeException("HTTP " + method + " " + url + " returned status " + response.statusCode() + ": " + response.body());
        }

        return result;
    }

    private void processExtractors(HookRequest hook, Map<String, String> result) {
        if (hook.getExtractors() == null || hook.getExtractors().isEmpty()) {
            return;
        }

        String body = result.get("body");
        for (Extractor extractor : hook.getExtractors()) {
            try {
                if (extractor.getJsonPath() != null && body != null) {
                    JsonNode node = objectMapper.readTree(body);
                    String value = extractJsonPath(node, extractor.getJsonPath());
                    if (value != null) {
                        sharedContext.put(extractor.getVariable(), value);
                        System.setProperty(extractor.getVariable(), value);
                        logger.debug("Extracted {} = {} from response", extractor.getVariable(), value);
                    }
                } else if (extractor.getHeader() != null) {
                    String headerValue = result.get("header." + extractor.getHeader());
                    if (headerValue != null) {
                        sharedContext.put(extractor.getVariable(), headerValue);
                        System.setProperty(extractor.getVariable(), headerValue);
                        logger.debug("Extracted {} = {} from header", extractor.getVariable(), headerValue);
                    }
                }
            } catch (Exception e) {
                logger.warn("Failed to extract value for variable '{}': {}", extractor.getVariable(), e.getMessage());
            }
        }
    }

    private String extractJsonPath(JsonNode node, String jsonPath) {
        // Simple JSON path extraction (supports $.field.nested)
        String[] parts = jsonPath.replace("$.", "").split("\\.");
        JsonNode current = node;
        for (String part : parts) {
            if (current == null) return null;

            // Handle array access like data[0]
            Matcher arrayMatcher = Pattern.compile("(\\w+)\\[(\\d+)]").matcher(part);
            if (arrayMatcher.matches()) {
                current = current.get(arrayMatcher.group(1));
                if (current != null && current.isArray()) {
                    int index = Integer.parseInt(arrayMatcher.group(2));
                    current = index < current.size() ? current.get(index) : null;
                }
            } else {
                current = current.get(part);
            }
        }
        return current != null ? current.asText() : null;
    }

    private void storeResult(HookRequest hook, Map<String, String> result) {
        if (hook.getStoreAs() != null && !hook.getStoreAs().isEmpty()) {
            String headerName = hook.getStoreAs();
            String authHeader = result.get("body");

            // If storeAs is "header", try to extract token from body and store as Authorization header
            if ("header".equalsIgnoreCase(headerName)) {
                try {
                    JsonNode node = objectMapper.readTree(authHeader);
                    String token = null;

                    // Common token field names
                    for (String field : List.of("access_token", "token", "accessToken", "id_token", "idToken")) {
                        if (node.has(field)) {
                            token = node.get(field).asText();
                            break;
                        }
                    }

                    if (token != null) {
                        sharedContext.put("Authorization", "Bearer " + token);
                        System.setProperty("Authorization", "Bearer " + token);
                        logger.info("Stored authorization token from response");
                    }
                } catch (Exception e) {
                    logger.warn("Failed to extract token from response body for storeAs header: {}", e.getMessage());
                }
            } else {
                sharedContext.put(headerName, authHeader);
                System.setProperty(headerName, authHeader);
            }
        }
    }

    private String interpolateVariables(String template, String baseUrl) {
        if (template == null) return null;

        Matcher matcher = VARIABLE_PATTERN.matcher(template);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            String varName = matcher.group(1);
            String value = sharedContext.getOrDefault(varName, System.getProperty(varName, ""));
            matcher.appendReplacement(result, Matcher.quoteReplacement(value));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    public Map<String, String> getSharedContext() {
        return sharedContext;
    }
}
