package com.performance.framework.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

/**
 * Applies system property overrides to loaded YAML configurations.
 *
 * Supported overrides (via -D flags):
 *   -Dperf.base.url=https://api.staging.com
 *   -Dperf.users=100
 *   -Dperf.duration=300
 *   -Dperf.ramp.up=60
 *   -Dperf.ramp.down=30
 *   -Dperf.users.per.sec=5.0
 *   -Dperf.type=stress
 *   -Dperf.think.time=0.5
 *   -Dperf.spike.multiplier=10
 *
 *   -Dperf.env=staging
 *   -Dperf.auth.token=xxx
 *   -Dperf.test.cases.file=path/to/file.yaml
 *
 * Any property prefixed with "perf." is logged when applied.
 */
public final class ConfigOverrides {

    private static final Logger logger = LoggerFactory.getLogger(ConfigOverrides.class);
    private static final String PREFIX = "perf.";

    private ConfigOverrides() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    public static void applyToLoadProfile(LoadProfileConfig config) {
        if (config == null) return;

        overrideInt("perf.users", value -> config.setUsers(value));
        overrideInt("perf.ramp.up", value -> config.setRampUpDuration(value));
        overrideInt("perf.ramp.down", value -> config.setRampDownDuration(value));
        overrideInt("perf.duration", value -> config.setSteadyDuration(value));
        overrideDouble("perf.users.per.sec", value -> config.setUsersPerSecond(value));
        overrideInt("perf.spike.multiplier", value -> config.setSpikeMultiplier(value));
        overrideString("perf.type", value -> config.setType(value));
    }

    public static void applyToTestCaseDefaults(TestCaseConfig.TestCaseDefaults defaults) {
        if (defaults == null) return;

        overrideDouble("perf.think.time", value -> defaults.setThinkTime(value));
        overrideDouble("perf.think.time.variance", value -> defaults.setThinkTimeVariance(value));
    }

    public static String getBaseUrl(String currentValue) {
        return overrideString("perf.base.url", currentValue);
    }

    public static String getAuthToken() {
        return System.getProperty("perf.auth.token");
    }

    public static String getTestCasesFile() {
        return System.getProperty("perf.test.cases.file");
    }

    public static String getEnvironment() {
        return System.getProperty("perf.env");
    }

    public static boolean hasOverrides() {
        return System.getProperties().stringPropertyNames().stream()
                .anyMatch(key -> key.startsWith(PREFIX));
    }

    public static void logAppliedOverrides() {
        Map<String, String> overrides = getAllOverrides();
        if (overrides.isEmpty()) {
            logger.info("No CLI overrides applied");
            return;
        }
        logger.info("Applied {} CLI override(s):", overrides.size());
        overrides.forEach((key, value) -> logger.info("  {} = {}", key, value));
    }

    public static Map<String, String> getAllOverrides() {
        return System.getProperties().stringPropertyNames().stream()
                .filter(key -> key.startsWith(PREFIX))
                .collect(java.util.stream.Collectors.toMap(
                        key -> key,
                        key -> System.getProperty(key)
                ));
    }

    // --- Private helpers ---

    private static void overrideInt(String property, java.util.function.IntConsumer setter) {
        String value = System.getProperty(property);
        if (value != null && !value.isBlank()) {
            try {
                setter.accept(Integer.parseInt(value.trim()));
                logger.debug("Override applied: {} = {}", property, value);
            } catch (NumberFormatException e) {
                logger.warn("Invalid integer for {}: {}", property, value);
            }
        }
    }

    private static void overrideDouble(String property, java.util.function.DoubleConsumer setter) {
        String value = System.getProperty(property);
        if (value != null && !value.isBlank()) {
            try {
                setter.accept(Double.parseDouble(value.trim()));
                logger.debug("Override applied: {} = {}", property, value);
            } catch (NumberFormatException e) {
                logger.warn("Invalid number for {}: {}", property, value);
            }
        }
    }

    private static String overrideString(String property, String currentValue) {
        String value = System.getProperty(property);
        if (value != null && !value.isBlank()) {
            logger.debug("Override applied: {} = {}", property, value);
            return value;
        }
        return currentValue;
    }

    private static void overrideString(String property, java.util.function.Consumer<String> setter) {
        String value = System.getProperty(property);
        if (value != null && !value.isBlank()) {
            setter.accept(value);
            logger.debug("Override applied: {} = {}", property, value);
        }
    }

    // Functional interface for double consumer
    @FunctionalInterface
    private interface DoubleConsumer {
        void accept(double value);
    }
}
