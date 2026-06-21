package com.performance.framework.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TestCaseConfig {

    private TestSuite testSuite;

    public TestSuite getTestSuite() { return testSuite; }
    public void setTestSuite(TestSuite testSuite) { this.testSuite = testSuite; }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class TestSuite {
        private String name;
        private String description;
        private String environment;
        private TestCaseDefaults defaults;
        private LoadProfileConfig loadProfile;
        private LifecycleConfig lifecycle;
        private List<TestCase> testCases;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getEnvironment() { return environment; }
        public void setEnvironment(String environment) { this.environment = environment; }
        public TestCaseDefaults getDefaults() { return defaults; }
        public void setDefaults(TestCaseDefaults defaults) { this.defaults = defaults; }
        public LoadProfileConfig getLoadProfile() { return loadProfile; }
        public void setLoadProfile(LoadProfileConfig loadProfile) { this.loadProfile = loadProfile; }
        public LifecycleConfig getLifecycle() { return lifecycle; }
        public void setLifecycle(LifecycleConfig lifecycle) { this.lifecycle = lifecycle; }
        public List<TestCase> getTestCases() { return testCases; }
        public void setTestCases(List<TestCase> testCases) { this.testCases = testCases; }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class TestCaseDefaults {
        private double thinkTime = 1.0;
        private double thinkTimeVariance = 0.5;
        private boolean correlationId = true;
        private List<Integer> statusCodes = List.of(200);

        public double getThinkTime() { return thinkTime; }
        public void setThinkTime(double thinkTime) { this.thinkTime = thinkTime; }
        public double getThinkTimeVariance() { return thinkTimeVariance; }
        public void setThinkTimeVariance(double thinkTimeVariance) { this.thinkTimeVariance = thinkTimeVariance; }
        public boolean isCorrelationId() { return correlationId; }
        public void setCorrelationId(boolean correlationId) { this.correlationId = correlationId; }
        public List<Integer> getStatusCodes() { return statusCodes; }
        public void setStatusCodes(List<Integer> statusCodes) { this.statusCodes = statusCodes; }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class TestCase {
        private String name;
        private String method;
        private String url;
        private Map<String, String> headers;
        private Map<String, String> queryParameters;
        private String body;
        private List<Integer> expectedStatus;
        private List<Extractor> extractors;
        private List<Assertion> assertions;
        private double thinkTime = -1;
        private int weight = 1;
        private List<String> tags;
        private String feeder;
        private Boolean followRedirects;
        private Integer connectTimeout;
        private Integer readTimeout;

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
        public List<Integer> getExpectedStatus() { return expectedStatus; }
        public void setExpectedStatus(List<Integer> expectedStatus) { this.expectedStatus = expectedStatus; }
        public List<Extractor> getExtractors() { return extractors; }
        public void setExtractors(List<Extractor> extractors) { this.extractors = extractors; }
        public List<Assertion> getAssertions() { return assertions; }
        public void setAssertions(List<Assertion> assertions) { this.assertions = assertions; }
        public double getThinkTime() { return thinkTime; }
        public void setThinkTime(double thinkTime) { this.thinkTime = thinkTime; }
        public int getWeight() { return weight; }
        public void setWeight(int weight) { this.weight = weight; }
        public List<String> getTags() { return tags; }
        public void setTags(List<String> tags) { this.tags = tags; }
        public String getFeeder() { return feeder; }
        public void setFeeder(String feeder) { this.feeder = feeder; }
        public Boolean getFollowRedirects() { return followRedirects; }
        public void setFollowRedirects(Boolean followRedirects) { this.followRedirects = followRedirects; }
        public Integer getConnectTimeout() { return connectTimeout; }
        public void setConnectTimeout(Integer connectTimeout) { this.connectTimeout = connectTimeout; }
        public Integer getReadTimeout() { return readTimeout; }
        public void setReadTimeout(Integer readTimeout) { this.readTimeout = readTimeout; }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Extractor {
        private String jsonPath;
        private String regex;
        private String header;
        private String variable;

        public String getJsonPath() { return jsonPath; }
        public void setJsonPath(String jsonPath) { this.jsonPath = jsonPath; }
        public String getRegex() { return regex; }
        public void setRegex(String regex) { this.regex = regex; }
        public String getHeader() { return header; }
        public void setHeader(String header) { this.header = header; }
        public String getVariable() { return variable; }
        public void setVariable(String variable) { this.variable = variable; }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Assertion {
        private String jsonPath;
        private String regex;
        private String header;
        private String expected;
        private String condition;

        public String getJsonPath() { return jsonPath; }
        public void setJsonPath(String jsonPath) { this.jsonPath = jsonPath; }
        public String getRegex() { return regex; }
        public void setRegex(String regex) { this.regex = regex; }
        public String getHeader() { return header; }
        public void setHeader(String header) { this.header = header; }
        public String getExpected() { return expected; }
        public void setExpected(String expected) { this.expected = expected; }
        public String getCondition() { return condition; }
        public void setCondition(String condition) { this.condition = condition; }
    }
}
