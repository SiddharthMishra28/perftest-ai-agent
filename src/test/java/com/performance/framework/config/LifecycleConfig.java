package com.performance.framework.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public class LifecycleConfig {

    private List<HookRequest> beforeSuite;
    private List<HookRequest> afterSuite;

    public List<HookRequest> getBeforeSuite() { return beforeSuite; }
    public void setBeforeSuite(List<HookRequest> beforeSuite) { this.beforeSuite = beforeSuite; }
    public List<HookRequest> getAfterSuite() { return afterSuite; }
    public void setAfterSuite(List<HookRequest> afterSuite) { this.afterSuite = afterSuite; }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class HookRequest {
        private String name;
        private String method;
        private String url;
        private Map<String, String> headers;
        private Map<String, String> queryParameters;
        private String body;
        private List<Extractor> extractors;
        private String storeAs;
        private boolean optional = false;
        private int retryCount = 0;
        private int retryDelayMs = 1000;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getMethod() { return method; }
        public void setMethod(String method) { this.method = method; }
        public String getUrl() { return url; }
        public void setUrl(String url) { this.url = url; }
        public Map<String, String> getHeaders() { return headers; }
        public void setHeaders(Map<String, String> headers) { this.headers = headers; }
        public Map<String, String> getQueryParameters() { return queryParameters; }
        public void setQueryParameters(Map<String, String> queryParameters) { this.queryParameters = queryParameters; }
        public String getBody() { return body; }
        public void setBody(String body) { this.body = body; }
        public List<Extractor> getExtractors() { return extractors; }
        public void setExtractors(List<Extractor> extractors) { this.extractors = extractors; }
        public String getStoreAs() { return storeAs; }
        public void setStoreAs(String storeAs) { this.storeAs = storeAs; }
        public boolean isOptional() { return optional; }
        public void setOptional(boolean optional) { this.optional = optional; }
        public int getRetryCount() { return retryCount; }
        public void setRetryCount(int retryCount) { this.retryCount = retryCount; }
        public int getRetryDelayMs() { return retryDelayMs; }
        public void setRetryDelayMs(int retryDelayMs) { this.retryDelayMs = retryDelayMs; }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Extractor {
        private String jsonPath;
        private String header;
        private String variable;

        public String getJsonPath() { return jsonPath; }
        public void setJsonPath(String jsonPath) { this.jsonPath = jsonPath; }
        public String getHeader() { return header; }
        public void setHeader(String header) { this.header = header; }
        public String getVariable() { return variable; }
        public void setVariable(String variable) { this.variable = variable; }
    }
}
