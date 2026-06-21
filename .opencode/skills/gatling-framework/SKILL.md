---
name: gatling-framework
description: Gatling performance testing framework with config-driven YAML test cases
metadata:
  audience: developers
  workflow: performance-testing
---

## What I do

I help you work with the Gatling performance testing framework that uses YAML-based test cases for configuration.

## When to use me

Use this skill when:
- Creating new performance test scenarios
- Modifying existing test cases
- Running performance tests
- Analyzing test results
- Understanding the framework structure

## Framework Structure

```
gatling-framework/
├── src/test/java/com/performance/
│   ├── framework/
│   │   ├── config/
│   │   │   ├── BaseSimulation.java        # Base class for all simulations
│   │   │   ├── ConfigLoader.java          # Loads YAML/JSON config
│   │   │   ├── TestConfig.java            # Environment config model
│   │   │   ├── TestCaseConfig.java        # Test case YAML model
│   │   │   └── LoadProfileConfig.java     # Load profile model
│   │   ├── simulation/
│   │   │   ├── ConfigDrivenSimulation.java # Dynamic YAML-based simulation
│   │   │   └── TestCaseExecutor.java      # Builds scenarios from YAML
│   │   ├── utils/
│   │   │   └── InjectionUtils.java        # Load pattern utilities
│   │   └── feeder/
│   │       └── FeederUtils.java           # CSV feeder helper
│   └── simulations/examples/              # Hardcoded simulation examples
├── src/test/resources/
│   ├── config/                            # Environment configs
│   │   ├── development.yaml
│   │   ├── staging.yaml
│   │   └── production.yaml
│   └── test-cases/                        # YAML test case files
│       ├── smoke-test-cases.yaml
│       ├── load-test-cases.yaml
│       ├── stress-test-cases.yaml
│       ├── spike-test-cases.yaml
│       └── soak-test-cases.yaml
└── pom.xml                                # Maven config with profiles
```

## Running Tests

### Config-Driven (Recommended)
```bash
# Smoke test
mvn gatling:test -Pconfig-smoke

# Load test
mvn gatling:test -Pconfig-load

# Stress test
mvn gatling:test -Pconfig-stress

# Custom YAML file
mvn gatling:test "-Dgatling.simulationClass=com.performance.framework.simulation.ConfigDrivenSimulation" "-Dtest.cases.file=src/test/resources/test-cases/my-test.yaml"
```

### With Environment Variables
```bash
# Override environment and base URL
TEST_ENVIRONMENT=staging PERF_TEST_BASE_URL=https://api.staging.com mvn gatling:test -Pconfig-load

# Override user count
PERF_TEST_USERS=100 mvn gatling:test -Pconfig-stress
```

### Hardcoded Simulations
```bash
mvn gatling:test -Psmoke
mvn gatling:test -Pload
mvn gatling:test -Pstress
```

## Creating Test Cases

1. Create a new YAML file in `src/test/resources/test-cases/`
2. Follow the schema (see `smoke-test-cases.yaml` for example)
3. Define endpoints with weights for realistic distribution
4. Use extractors to chain data between requests
5. Run with config-driven profile

## YAML Schema Quick Reference

```yaml
testSuite:
  name: "Suite Name"
  environment: development
  defaults:
    thinkTime: 1
    thinkTimeVariance: 0.5
  loadProfile:
    type: constant|ramp|stress|spike|atonce|staged
    users: 10
    steadyDuration: 60
  testCases:
    - name: "Endpoint"
      method: GET
      url: /api/endpoint
      expectedStatus: [200]
      weight: 10
      thinkTime: 1
```

## Key Features

- **Weighted Test Cases**: Use `weight` to control request distribution
- **Data Chaining**: Use `extractors` to pass data between requests
- **Think Time**: Configurable pause between requests with variance
- **Environment Override**: Use env vars for CI/CD flexibility
- **Tag Filtering**: Use `tags` to categorize and filter test cases
