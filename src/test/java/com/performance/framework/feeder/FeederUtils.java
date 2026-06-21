package com.performance.framework.feeder;

import io.gatling.javaapi.core.FeederBuilder;
import static io.gatling.javaapi.core.CoreDsl.*;

public final class FeederUtils {

    private FeederUtils() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    public static FeederBuilder<String> csvFeeder(String filePath) {
        return csv(filePath);
    }

    public static FeederBuilder<String> csvFeeder(String filePath, String separator) {
        return csv(filePath, separator.charAt(0));
    }
}
