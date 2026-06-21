package com.performance.framework.simulation;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.performance.framework.config.BaseSimulation;
import com.performance.framework.config.ConfigOverrides;
import com.performance.framework.config.LifecycleConfig;
import com.performance.framework.config.TestCaseConfig;
import com.performance.framework.config.TestCaseConfig.TestSuite;
import com.performance.framework.config.LoadProfileConfig;
import io.gatling.javaapi.core.PopulationBuilder;
import io.gatling.javaapi.core.ScenarioBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class ConfigDrivenSimulation extends BaseSimulation {

    private static final Logger logger = LoggerFactory.getLogger(ConfigDrivenSimulation.class);
    private static final ObjectMapper yamlMapper = new ObjectMapper(new YAMLFactory());

    private final String testCasesFile;
    private final LifecycleExecutor lifecycleExecutor;

    public ConfigDrivenSimulation() {
        this.testCasesFile = resolveTestCasesFile();
        this.lifecycleExecutor = new LifecycleExecutor();

        TestSuite testSuite = loadTestCases(testCasesFile);

        // Apply CLI overrides to load profile and defaults
        ConfigOverrides.applyToLoadProfile(testSuite.getLoadProfile());
        ConfigOverrides.applyToTestCaseDefaults(testSuite.getDefaults());
        ConfigOverrides.logAppliedOverrides();

        logSimulationStart(testSuite.getName());

        // Execute beforeSuite hooks
        LifecycleConfig lifecycle = testSuite.getLifecycle();
        if (lifecycle != null && lifecycle.getBeforeSuite() != null) {
            lifecycleExecutor.executeBeforeSuite(lifecycle.getBeforeSuite(), baseUrl);
        }

        // Build scenario from test cases
        ScenarioBuilder scenario = TestCaseExecutor.buildScenario(
                testSuite,
                httpProtocol,
                testSuite.getName()
        );

        // Build injection profile
        LoadProfileConfig loadProfile = testSuite.getLoadProfile();
        if (loadProfile == null) {
            loadProfile = createDefaultLoadProfile();
        }

        PopulationBuilder population = TestCaseExecutor.buildInjectionProfile(
                scenario,
                loadProfile,
                httpProtocol
        );

        setUp(population);

        // Register afterSuite hooks as shutdown hook
        if (lifecycle != null && lifecycle.getAfterSuite() != null) {
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                logger.info("Executing afterSuite hooks...");
                lifecycleExecutor.executeAfterSuite(lifecycle.getAfterSuite(), baseUrl);
            }));
        }

        logSimulationEnd(testSuite.getName());
    }

    private TestSuite loadTestCases(String filePath) {
        try {
            Path path = Paths.get(filePath);
            if (Files.exists(path)) {
                logger.info("Loading test cases from file: {}", filePath);
                return yamlMapper.readValue(Files.newInputStream(path), TestCaseConfig.class).getTestSuite();
            }

            // Try classpath
            String resourcePath = filePath.startsWith("/") ? filePath : "/" + filePath;
            InputStream is = getClass().getResourceAsStream(resourcePath);
            if (is != null) {
                logger.info("Loading test cases from classpath: {}", resourcePath);
                return yamlMapper.readValue(is, TestCaseConfig.class).getTestSuite();
            }

            throw new RuntimeException("Test cases file not found: " + filePath);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load test cases from: " + filePath, e);
        }
    }

    private String resolveTestCasesFile() {
        // 1. CLI override (-Dperf.test.cases.file=...)
        String file = ConfigOverrides.getTestCasesFile();
        if (file != null && !file.isBlank()) {
            return file;
        }

        // 2. Environment variable
        file = System.getenv("TEST_CASES_FILE");
        if (file != null && !file.isBlank()) {
            return file;
        }

        // 3. System property
        file = System.getProperty("test.cases.file");
        if (file != null && !file.isBlank()) {
            return file;
        }

        // 4. Default based on test type
        String testType = System.getenv("TEST_TYPE");
        if (testType == null || testType.isBlank()) {
            testType = "smoke";
        }

        return "src/test/resources/test-cases/" + testType + "-test-cases.yaml";
    }

    private LoadProfileConfig createDefaultLoadProfile() {
        LoadProfileConfig config = new LoadProfileConfig();
        config.setType("constant");
        config.setUsers(10);
        config.setRampUpDuration(10);
        config.setSteadyDuration(60);
        config.setRampDownDuration(10);
        config.setUsersPerSecond(1.0);
        return config;
    }
}
