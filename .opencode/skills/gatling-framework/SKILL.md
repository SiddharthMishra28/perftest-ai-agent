---
name: gatling-framework
description: Gatling performance testing framework with config-driven YAML test cases and lifecycle hooks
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
├── src/test/java/com/performance/framework/
│   ├── config/
│   │   ├── BaseSimulation.java       # Base class for all simulations
│   │   ├── TestCaseConfig.java       # Test case + lifecycle YAML model
│   │   ├── LoadProfileConfig.java    # Load profile model
│   │   ├── LifecycleConfig.java      # beforeSuite/afterSuite model
│   │   └── ConfigOverrides.java      # CLI -D flag overrides
│   └── simulation/
│       ├── ConfigDrivenSimulation.java # Main entry point
│       ├── TestCaseExecutor.java       # Builds scenarios from YAML
│       └── LifecycleExecutor.java      # Executes before/after hooks
├── src/test/resources/test-cases/    # YAML test case files
│   ├── smoke-test-cases.yaml
│   ├── load-test-cases.yaml
│   ├── stress-test-cases.yaml
│   ├── spike-test-cases.yaml
│   └── soak-test-cases.yaml
└── pom.xml                          # Maven config with profiles
```

## Running Tests

```bash
# Smoke test
mvn gatling:test -Psmoke

# Load test
mvn gatling:test -Pload

# Stress test
mvn gatling:test -Pstress

# Spike test
mvn gatling:test -Pspike

# Soak test
mvn gatling:test -Psoak

# Custom YAML file
mvn gatling:test "-Dperf.test.cases.file=my-test.yaml"
```

## CLI Overrides

Override any YAML value at runtime:

```bash
mvn gatling:test -Psmoke \
  "-Dperf.base.url=https://api.staging.com" \
  "-Dperf.users=100" \
  "-Dperf.auth.token=eyJhbG..."
```

Common flags:
- `-Dperf.base.url` — Base URL
- `-Dperf.users` — Virtual users
- `-Dperf.duration` — Steady duration (sec)
- `-Dperf.type` — Load profile type
- `-Dperf.auth.token` — OAuth token
- `-Dperf.test.cases.file` — YAML file path

## Creating Test Cases

1. Create a new YAML file in `src/test/resources/test-cases/`
2. Follow the schema (see `smoke-test-cases.yaml` for example)
3. Define endpoints with weights for realistic distribution
4. Use lifecycle hooks for setup/teardown (OAuth, data seeding)
5. Run with Maven profile

## YAML Schema Quick Reference

```yaml
testSuite:
  name: "Suite Name"
  
  lifecycle:
    beforeSuite:
      - name: "Get OAuth Token"
        method: POST
        url: https://auth.example.com/oauth/token
        body: "client_id=xxx&grant_type=client_credentials"
        extractors:
          - jsonPath: $.access_token
            variable: authToken
        storeAs: header
    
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
      headers:
        Authorization: "Bearer ${authToken}"
      expectedStatus: [200]
      weight: 10
      thinkTime: 1
```

## Key Features

- **Config-Driven**: All test logic in YAML, no code changes needed
- **Lifecycle Hooks**: beforeSuite/afterSuite for setup and teardown
- **CLI Overrides**: Override any value via `-D` flags
- **Weighted Test Cases**: Use `weight` to control request distribution
- **Data Chaining**: Use `extractors` to pass data between requests
- **Think Time**: Configurable pause between requests with variance
