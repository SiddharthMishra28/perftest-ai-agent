package com.performance.framework.simulation;

import com.performance.framework.config.TestCaseConfig;
import com.performance.framework.config.TestCaseConfig.TestSuite;
import com.performance.framework.config.TestCaseConfig.TestCase;
import com.performance.framework.config.LoadProfileConfig;
import com.performance.framework.config.LoadProfileConfig.Stage;
import io.gatling.javaapi.core.*;
import io.gatling.javaapi.http.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.*;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

public final class TestCaseExecutor {

    private static final Logger logger = LoggerFactory.getLogger(TestCaseExecutor.class);

    private TestCaseExecutor() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    public static ScenarioBuilder buildScenario(
            TestSuite testSuite,
            HttpProtocolBuilder protocol,
            String scenarioName) {

        List<TestCase> testCases = testSuite.getTestCases();
        TestCaseConfig.TestCaseDefaults defaults = testSuite.getDefaults();

        if (testCases == null || testCases.isEmpty()) {
            throw new IllegalArgumentException("No test cases found in test suite: " + testSuite.getName());
        }

        // Build scenario by chaining exec calls
        ScenarioBuilder scenario = scenario(scenarioName);
        for (TestCase tc : testCases) {
            ChainBuilder action = buildTestCaseAction(tc, defaults);
            scenario = scenario.exec(action);
        }

        return scenario;
    }

    private static ChainBuilder buildTestCaseAction(TestCase testCase, TestCaseConfig.TestCaseDefaults defaults) {
        return exec(buildHttpRequest(testCase))
                .pause(calculateThinkTime(testCase, defaults));
    }

    private static ChainBuilder buildHttpRequest(TestCase testCase) {
        String url = testCase.getUrl();
        String method = testCase.getMethod().toUpperCase();

        HttpRequestActionBuilder requestBuilder;

        switch (method) {
            case "GET":
                requestBuilder = http(testCase.getName()).get(url);
                break;
            case "POST":
                requestBuilder = http(testCase.getName()).post(url);
                if (testCase.getBody() != null) {
                    requestBuilder = requestBuilder.body(StringBody(testCase.getBody()));
                }
                break;
            case "PUT":
                requestBuilder = http(testCase.getName()).put(url);
                if (testCase.getBody() != null) {
                    requestBuilder = requestBuilder.body(StringBody(testCase.getBody()));
                }
                break;
            case "DELETE":
                requestBuilder = http(testCase.getName()).delete(url);
                break;
            case "PATCH":
                requestBuilder = http(testCase.getName()).patch(url);
                if (testCase.getBody() != null) {
                    requestBuilder = requestBuilder.body(StringBody(testCase.getBody()));
                }
                break;
            default:
                throw new IllegalArgumentException("Unsupported HTTP method: " + method);
        }

        // Add query parameters
        if (testCase.getQueryParameters() != null) {
            for (Map.Entry<String, String> param : testCase.getQueryParameters().entrySet()) {
                requestBuilder = requestBuilder.queryParam(param.getKey(), param.getValue());
            }
        }

        // Add headers
        if (testCase.getHeaders() != null) {
            for (Map.Entry<String, String> header : testCase.getHeaders().entrySet()) {
                requestBuilder = requestBuilder.header(header.getKey(), header.getValue());
            }
        }

        // Configure status check
        if (testCase.getExpectedStatus() != null && !testCase.getExpectedStatus().isEmpty()) {
            if (testCase.getExpectedStatus().size() == 1) {
                requestBuilder = requestBuilder.check(status().is(testCase.getExpectedStatus().get(0)));
            } else {
                requestBuilder = requestBuilder.check(status().in(testCase.getExpectedStatus()));
            }
        }

        // Wrap in ChainBuilder by returning exec result
        return exec(requestBuilder);
    }

    private static Duration calculateThinkTime(TestCase testCase, TestCaseConfig.TestCaseDefaults defaults) {
        double thinkTime = testCase.getThinkTime() >= 0 ? testCase.getThinkTime() : defaults.getThinkTime();
        double variance = defaults.getThinkTimeVariance();

        if (thinkTime <= 0) {
            return Duration.ofMillis(0);
        }

        double min = thinkTime * (1 - variance);
        double max = thinkTime * (1 + variance);
        double actual = min + (Math.random() * (max - min));

        return Duration.ofMillis((long) (actual * 1000));
    }

    public static PopulationBuilder buildInjectionProfile(
            ScenarioBuilder scenario,
            LoadProfileConfig loadProfile,
            HttpProtocolBuilder protocol) {

        String type = loadProfile.getType().toLowerCase();

        switch (type) {
            case "constant":
                return buildConstantProfile(scenario, loadProfile, protocol);
            case "ramp":
                return buildRampProfile(scenario, loadProfile, protocol);
            case "stress":
                return buildStressProfile(scenario, loadProfile, protocol);
            case "spike":
                return buildSpikeProfile(scenario, loadProfile, protocol);
            case "atonce":
                return buildAtOnceProfile(scenario, loadProfile, protocol);
            case "staged":
                return buildStagedProfile(scenario, loadProfile, protocol);
            default:
                logger.warn("Unknown load profile type '{}', defaulting to constant", type);
                return buildConstantProfile(scenario, loadProfile, protocol);
        }
    }

    private static PopulationBuilder buildConstantProfile(
            ScenarioBuilder scenario, LoadProfileConfig config, HttpProtocolBuilder protocol) {
        return scenario.injectOpen(
                nothingFor(5),
                constantUsersPerSec(config.getUsersPerSecond()).during(config.getSteadyDuration())
        ).protocols(protocol);
    }

    private static PopulationBuilder buildRampProfile(
            ScenarioBuilder scenario, LoadProfileConfig config, HttpProtocolBuilder protocol) {
        return scenario.injectOpen(
                nothingFor(5),
                rampUsers(config.getUsers()).during(config.getRampUpDuration())
        ).protocols(protocol);
    }

    private static PopulationBuilder buildStressProfile(
            ScenarioBuilder scenario, LoadProfileConfig config, HttpProtocolBuilder protocol) {
        return scenario.injectOpen(
                nothingFor(5),
                rampUsers(config.getUsers()).during(config.getRampUpDuration()),
                constantUsersPerSec(config.getUsersPerSecond()).during(config.getSteadyDuration()),
                rampUsers(0).during(config.getRampDownDuration())
        ).protocols(protocol);
    }

    private static PopulationBuilder buildSpikeProfile(
            ScenarioBuilder scenario, LoadProfileConfig config, HttpProtocolBuilder protocol) {
        int spikeUsers = config.getUsers() * config.getSpikeMultiplier();
        return scenario.injectOpen(
                nothingFor(5),
                rampUsers(config.getUsers()).during(config.getRampUpDuration()),
                constantUsersPerSec(config.getUsersPerSecond()).during(config.getSteadyDuration() / 3),
                atOnceUsers(spikeUsers),
                nothingFor(10),
                constantUsersPerSec(config.getUsersPerSecond()).during(config.getSteadyDuration() / 3)
        ).protocols(protocol);
    }

    private static PopulationBuilder buildAtOnceProfile(
            ScenarioBuilder scenario, LoadProfileConfig config, HttpProtocolBuilder protocol) {
        return scenario.injectOpen(
                atOnceUsers(config.getUsers())
        ).protocols(protocol);
    }

    private static PopulationBuilder buildStagedProfile(
            ScenarioBuilder scenario, LoadProfileConfig config, HttpProtocolBuilder protocol) {

        if (config.getStages() == null || config.getStages().isEmpty()) {
            return buildConstantProfile(scenario, config, protocol);
        }

        // For staged profiles, use stress pattern with first and last stages
        Stage firstStage = config.getStages().get(0);
        Stage lastStage = config.getStages().get(config.getStages().size() - 1);

        return scenario.injectOpen(
                nothingFor(5),
                rampUsers(firstStage.getUsers()).during(Duration.ofSeconds(firstStage.getDuration())),
                constantUsersPerSec(firstStage.getUsersPerSecond() > 0 ? firstStage.getUsersPerSecond() : 1.0)
                        .during(Duration.ofSeconds(lastStage.getDuration()))
        ).protocols(protocol);
    }
}
