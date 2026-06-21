# Gatling Performance Testing Framework

<div align="center">

**A Super Configurable, Ultra-Capable, and Scalable Performance Testing Framework**

Built with Java | Powered by Gatling 3.15 Community Edition | CI/CD Ready for GitLab

[![Gatling](https://img.shields.io/badge/Gatling-3.15-FF6B00?logo=gatling)](https://gatling.io)
[![Java](https://img.shields.io/badge/Java-17+-007396?logo=openjdk)](https://openjdk.org)
[![Maven](https://img.shields.io/badge/Maven-3.6+-C71A36?logo=apache-maven)](https://maven.apache.org)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

**100% Community Edition - No Enterprise Dependencies**

</div>

---

## What Is This?

This is a **complete performance testing framework** that makes it easy to:

- Write load tests using **Java code** (no GUI needed!)
- Run tests **locally** or in **CI/CD pipelines**
- Generate **beautiful HTML reports** automatically
- Configure everything using **YAML files** (no code changes needed!)
- Support **multiple test types**: smoke, load, stress, spike, soak

### Think of it like this:

> **Gatling** = The engine (like a car engine)
> **This Framework** = The complete car (with steering wheel, pedals, GPS, etc.)
> **You** = The driver (you decide where to go and how fast!)

---

## Table of Contents

1. [What Is Performance Testing?](#what-is-performance-testing)
2. [Why Choose Gatling?](#why-choose-gatling)
3. [Prerequisites](#prerequisites)
4. [Quick Start (5 Minutes)](#quick-start-5-minutes)
5. [Project Structure Explained](#project-structure-explained)
6. [Understanding the Configuration](#understanding-the-configuration)
7. [Config-Driven Test Cases (YAML)](#config-driven-test-cases-yaml)
8. [Writing Your First Test](#writing-your-first-test)
9. [Running Tests](#running-tests)
10. [CLI Overrides](#cli-overrides)
11. [Test Types Explained](#test-types-explained)
12. [Lifecycle Hooks (beforeSuite/afterSuite)](#lifecycle-hooks-beforesuiteaftersuite)
13. [OpenCode Agent Integration](#opencode-agent-integration)
14. [Understanding Reports](#understanding-reports)
15. [CI/CD Integration](#cicd-integration)
16. [Troubleshooting](#troubleshooting)
17. [FAQ](#faq)
18. [Resources](#resources)

---

## What Is Performance Testing?

**Performance testing** checks how your application behaves under load. Imagine:

- **10 users** using your website → Everything works fine
- **100 users** using your website → Still okay
- **1,000 users** using your website → Uh oh, it's slow!
- **10,000 users** using your website → CRASH! 💥

Performance testing helps you find these breaking points **before your users do**.

### Types of Performance Tests:

| Test Type | What It Does | When to Use |
|-----------|--------------|-------------|
| **Smoke Test** | Quick sanity check with minimal load | Before every deployment |
| **Load Test** | Simulates expected user load | Regular testing |
| **Stress Test** | Pushes beyond normal load | Find breaking point |
| **Spike Test** | Sudden burst of users | Test resilience |
| **Soak Test** | Extended duration test | Find memory leaks |

---

## Why Choose Gatling?

**Gatling** is a modern load testing tool that's:

- **Fast** - Can simulate thousands of users with minimal resources
- **Code-based** - Write tests in Java (version control friendly!)
- **Beautiful Reports** - Generates HTML reports with charts
- **CI/CD Ready** - Integrates with GitLab, GitHub, Jenkins
- **Open Source** - Completely free to use (Community Edition)
- **No Enterprise Lock-in** - All features available without paid license

**vs. JMeter:**
- Gatling is 2-3x faster
- Gatling generates better reports
- Gatling uses code (easier to maintain)
- Gatling is better for CI/CD

---

## Prerequisites

Before you start, make sure you have:

### Required:
1. **Java JDK 17 or higher** (OpenJDK recommended)
   ```bash
   java -version
   # Should show: openjdk version "17.x.x" or higher
   ```

2. **Maven 3.6.3 or higher** (or use the included Maven Wrapper)
   ```bash
   mvn -version
   # Should show: Apache Maven 3.x.x
   ```

3. **Git** (for version control)
   ```bash
   git --version
   ```

### Recommended IDE:
- **IntelliJ IDEA** (Community Edition is free)
- **VS Code** with Java extensions
- **Eclipse**

### Download Links:
- Java: https://adoptium.net/
- Maven: https://maven.apache.org/download.cgi
- IntelliJ: https://www.jetbrains.com/idea/download/

---

## Quick Start (5 Minutes)

### Step 1: Clone or Download

```bash
# Clone the repository
git clone https://github.com/your-org/gatling-framework.git

# Navigate to the project
cd gatling-framework
```

### Step 2: Verify Setup

```bash
# Check Java
java -version

# Check Maven (or use mvnw)
./mvnw -version  # Linux/Mac
mvnw.cmd -version  # Windows
```

### Step 3: Run Your First Test

```bash
# Run the example simulation
./mvnw gatling:test  # Linux/Mac
mvnw.cmd gatling:test  # Windows
```

### Step 4: View Results

After the test completes, open:
```
target/gatling/results/index.html
```

**Congratulations!** You just ran your first performance test! 🎉

---

## Project Structure Explained

```
gatling-framework/
├── .gitlab-ci.yml                    # CI/CD pipeline configuration
├── .opencode/                        # OpenCode agent configuration
│   ├── agents/
│   │   └── perf-test.md             # Performance testing agent
│   ├── tools/
│   │   ├── perf-plan.ts             # Plan test strategy tool
│   │   ├── perf-write-test.ts       # Generate YAML test cases tool
│   │   ├── perf-run.ts              # Execute tests tool
│   │   └── perf-report.ts           # Parse results tool
│   └── skills/
│       └── gatling-framework/
│           └── SKILL.md             # Framework knowledge base
├── pom.xml                           # Maven build file (dependencies)
├── .gatling/
│   └── package.conf                  # Gatling configuration
├── src/
│   └── test/
│       └── java/com/performance/
│           ├── framework/
│           │   ├── config/
│           │   │   ├── BaseSimulation.java       # Base class for all tests
│           │   │   ├── TestCaseConfig.java       # Test case + lifecycle YAML model
│           │   │   ├── LoadProfileConfig.java    # Load profile model
│           │   │   ├── LifecycleConfig.java      # beforeSuite/afterSuite model
│           │   │   └── ConfigOverrides.java      # CLI -D flag overrides
│           │   └── simulation/
│           │       ├── ConfigDrivenSimulation.java # Main entry point
│           │       ├── TestCaseExecutor.java       # Builds scenarios from YAML
│           │       └── LifecycleExecutor.java      # Executes before/after hooks
│       └── resources/
│           └── test-cases/                        # YAML test case files
│               ├── smoke-test-cases.yaml
│               ├── load-test-cases.yaml
│               ├── stress-test-cases.yaml
│               ├── spike-test-cases.yaml
│               └── soak-test-cases.yaml
```

### Key Files Explained:

| File | Purpose | What It Does |
|------|---------|--------------|
| `pom.xml` | Build configuration | Maven profiles for each test type |
| `BaseSimulation.java` | Base class | HTTP protocol, headers, auth resolution |
| `TestCaseConfig.java` | Test case model | Defines YAML test case + lifecycle schema |
| `LoadProfileConfig.java` | Load profile model | Defines injection strategies |
| `LifecycleConfig.java` | Lifecycle model | beforeSuite/afterSuite hook definitions |
| `ConfigOverrides.java` | CLI overrides | Applies `-D` flag overrides to config |
| `ConfigDrivenSimulation.java` | Main entry point | Reads YAML, runs lifecycle, executes tests |
| `TestCaseExecutor.java` | Scenario builder | Converts YAML test cases to Gatling scenarios |
| `LifecycleExecutor.java` | Hook executor | Runs beforeSuite/afterSuite HTTP calls |
| `*.yaml` (test-cases/) | Test case files | Define endpoints, load profiles, lifecycle |

---

## Understanding the Configuration

Everything is configured via YAML test case files in `src/test/resources/test-cases/`. Each file contains:

1. **Test suite metadata** — name, description, environment
2. **Lifecycle hooks** — beforeSuite/afterSuite setup and teardown
3. **Load profile** — how many users, ramp-up, duration
4. **Test cases** — endpoints, methods, headers, assertions

### Configuration Priority

Values are resolved in this order (highest to lowest):

```
CLI -D flags (-Dperf.users=100)
    ↓
Environment Variables (PERF_TEST_BASE_URL)
    ↓
YAML File Values (loadProfile.users: 50)
    ↓
Default Values (users: 10)
```

### Quick Override Examples

```bash
# Override base URL
mvn gatling:test -Psmoke "-Dperf.base.url=https://api.staging.com"

# Override user count
mvn gatling:test -Pload "-Dperf.users=100"

# Override auth token
mvn gatling:test -Psmoke "-Dperf.auth.token=eyJhbG..."
```

See [CLI Overrides](#cli-overrides) for all available flags.

---

## Config-Driven Test Cases (YAML)

**The recommended approach** is to define test cases entirely in YAML files. No Java code changes needed!

### Why Config-Driven?

- **Non-developers** can create and modify tests
- **Version control** test cases separately from code
- **Reuse** the same simulation class for all test types
- **CI/CD friendly** - change test cases without rebuilding

### YAML Test Case Structure

Create YAML files in `src/test/resources/test-cases/`:

```yaml
testSuite:
  name: "My Test Suite"
  description: "What this test validates"
  environment: staging

  defaults:
    thinkTime: 1
    thinkTimeVariance: 0.5
    correlationId: true
    statusCodes: [200]

  loadProfile:
    type: ramp
    users: 50
    rampUpDuration: 60
    steadyDuration: 120

  testCases:
    - name: "Get Products"
      method: GET
      url: /api/products
      queryParameters:
        page: "1"
        limit: "10"
      expectedStatus: [200]
      weight: 40
      thinkTime: 2
      tags: [products, read]

    - name: "Create Order"
      method: POST
      url: /api/orders
      body: '{"productId": "1", "quantity": 1}'
      expectedStatus: [201]
      weight: 20
      thinkTime: 0
      tags: [orders, write]
```

### Test Case Fields

| Field | Type | Description |
|-------|------|-------------|
| `name` | string | Request name shown in reports |
| `method` | string | HTTP method (GET, POST, PUT, DELETE, PATCH) |
| `url` | string | Endpoint URL (relative to base URL) |
| `queryParameters` | map | URL query parameters |
| `headers` | map | Custom HTTP headers |
| `body` | string | Request body (for POST/PUT/PATCH) |
| `expectedStatus` | list | Expected HTTP status codes |
| `weight` | int | Relative weight for random selection (higher = more frequent) |
| `thinkTime` | number | Pause in seconds after this request |
| `tags` | list | Tags for filtering test cases |
| `extractors` | list | Extract response values into session variables |
| `assertions` | list | Validate response data |

### Load Profile Types

| Type | Description | Key Parameters |
|------|-------------|----------------|
| `constant` | Fixed users per second | `usersPerSecond`, `steadyDuration` |
| `ramp` | Gradually increase users | `users`, `rampUpDuration` |
| `stress` | Ramp up then hold at peak | `users`, `rampUpDuration`, `steadyDuration` |
| `spike` | Sudden burst of users | `users`, `spikeMultiplier`, `steadyDuration` |
| `atonce` | All users at once | `users` |
| `staged` | Multi-stage profile | `stages` (list of users/duration) |

### Running Config-Driven Tests

```bash
# Using Maven profiles
mvn gatling:test -Pconfig-smoke
mvn gatling:test -Pconfig-load
mvn gatling:test -Pconfig-stress
mvn gatling:test -Pconfig-spike
mvn gatling:test -Pconfig-soak

# Using custom YAML file
mvn gatling:test \
  "-Dgatling.simulationClass=com.performance.framework.simulation.ConfigDrivenSimulation" \
  "-Dtest.cases.file=src/test/resources/test-cases/my-custom-test.yaml"

# With environment overrides
TEST_ENVIRONMENT=staging PERF_TEST_BASE_URL=https://api.staging.com \
  mvn gatling:test -Pconfig-load
```

### Example Test Case Files

See `src/test/resources/test-cases/` for complete examples:
- `smoke-test-cases.yaml` - Quick sanity checks
- `load-test-cases.yaml` - Normal load testing
- `stress-test-cases.yaml` - Find breaking point
- `spike-test-cases.yaml` - Sudden burst testing
- `soak-test-cases.yaml` - Long duration testing

---

## Writing Your First Test

### Simple Test (Copy & Paste!)

```java
package com.performance.simulations;

import com.performance.framework.config.BaseSimulation;
import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;
import io.gatling.javaapi.core.*;
import io.gatling.javaapi.http.*;

public class MyFirstTest extends BaseSimulation {

    @Override
    protected void configureSimulation() {
        // Define HTTP protocol
        HttpProtocolBuilder httpProtocol = buildHttpProtocol();

        // Define a scenario
        ScenarioBuilder scenario = scenario("My First Test")
            .exec(
                http("Get Products")
                    .get("/api/products")
                    .check(status().is(200))
            );

        // Setup injection (load) profile
        setUp(
            scenario.injectOpen(
                rampUsers(10).during(10)  // 10 users over 10 seconds
            )
        ).protocols(httpProtocol);
    }
}
```

### More Complex Example

```java
package com.performance.simulations;

import com.performance.framework.config.BaseSimulation;
import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;
import io.gatling.javaapi.core.*;
import io.gatling.javaapi.http.*;

public class ECommerceTest extends BaseSimulation {

    @Override
    protected void configureSimulation() {
        HttpProtocolBuilder httpProtocol = buildHttpProtocol();

        // Scenario 1: Browse Products
        ScenarioBuilder browseProducts = scenario("Browse Products")
            .exec(
                http("Get All Products")
                    .get("/api/products")
                    .check(status().is(200))
            )
            .pause(2)  // Think time: 2 seconds
            .exec(
                http("Get Product Detail")
                    .get("/api/products/1")
                    .check(status().is(200))
            );

        // Scenario 2: Search Products
        ScenarioBuilder searchProducts = scenario("Search Products")
            .exec(
                http("Search")
                    .get("/api/products/search?q=laptop")
                    .check(status().is(200))
                    .check(jsonPath("$.results").exists())
            );

        // Scenario 3: Add to Cart
        ScenarioBuilder addToCart = scenario("Add to Cart")
            .exec(
                http("Add Product to Cart")
                    .post("/api/cart/items")
                    .body(StringBody("{\"productId\": 1, \"quantity\": 1}"))
                    .check(status().is(201))
            );

        // Setup with mixed scenarios
        setUp(
            browseProducts.injectOpen(rampUsers(50).during(30)),
            searchProducts.injectOpen(constantUsersPerSec(5).during(30)),
            addToCart.injectOpen(rampUsers(20).during(30))
        ).protocols(httpProtocol);
    }
}
```

### Using Feeders (Test Data)

```java
// Load data from CSV
FeederBuilder<String> csvFeeder = csv("data/users.csv").circular();

ScenarioBuilder scenario = scenario("Login Test")
    .feed(csvFeeder)  // Feed data to each user
    .exec(
        http("Login")
            .post("/api/auth/login")
            .body(StringBody(
                "{\"username\": \"${username}\", \"password\": \"${password}\"}"
            ))
            .check(status().is(200))
    );
```

**CSV File (data/users.csv):**
```csv
username,password
john.doe,secret123
jane.smith,password456
bob.wilson,test789
```

---

## Running Tests

### Basic Commands

```bash
# Run smoke test
mvn gatling:test -Psmoke

# Run load test
mvn gatling:test -Pload

# Run stress test
mvn gatling:test -Pstress

# Run spike test
mvn gatling:test -Pspike

# Run soak test
mvn gatling:test -Psoak
```

### Using Custom YAML File

```bash
# Run with a custom test case file
mvn gatling:test "-Dperf.test.cases.file=src/test/resources/test-cases/my-custom-test.yaml"

# Or using environment variable
TEST_CASES_FILE=src/test/resources/test-cases/my-test.yaml mvn gatling:test -Psmoke
```

### Using Environment Variables

```bash
# Override base URL and user count
PERF_TEST_BASE_URL=https://api.staging.com \
  mvn gatling:test -Pload

# Override auth token
AUTH_TOKEN=eyJhbGciOiJSUzI1NiIs... \
  mvn gatling:test -Psmoke
```

---

## CLI Overrides

Override any YAML value at runtime using `-D` flags. **CLI flags take highest priority** over YAML values and environment variables.

### Supported Overrides

| Flag | Overrides | Example |
|------|-----------|---------|
| `-Dperf.base.url` | Base URL | `-Dperf.base.url=https://api.staging.com` |
| `-Dperf.users` | Virtual users | `-Dperf.users=100` |
| `-Dperf.duration` | Steady duration (sec) | `-Dperf.duration=300` |
| `-Dperf.ramp.up` | Ramp up duration (sec) | `-Dperf.ramp.up=60` |
| `-Dperf.ramp.down` | Ramp down duration (sec) | `-Dperf.ramp.down=30` |
| `-Dperf.type` | Load profile type | `-Dperf.type=stress` |
| `-Dperf.users.per.sec` | Users per second | `-Dperf.users.per.sec=5.0` |
| `-Dperf.spike.multiplier` | Spike multiplier | `-Dperf.spike.multiplier=10` |
| `-Dperf.think.time` | Default think time (sec) | `-Dperf.think.time=0.5` |
| `-Dperf.auth.token` | OAuth token (adds Bearer header) | `-Dperf.auth.token=eyJhbG...` |
| `-Dperf.test.cases.file` | YAML test case file path | `-Dperf.test.cases.file=my-test.yaml` |
| `-Dperf.env` | Environment name | `-Dperf.env=staging` |

### Examples

```bash
# Override base URL and user count
mvn gatling:test -Psmoke \
  "-Dperf.base.url=https://api.staging.com" \
  "-Dperf.users=50"

# Run stress test with custom duration
mvn gatling:test -Pstress \
  "-Dperf.duration=600" \
  "-Dperf.ramp.up=120"

# Switch load profile type at runtime
mvn gatling:test -Pload \
  "-Dperf.type=spike" \
  "-Dperf.users=20"

# Override auth token for authenticated endpoints
mvn gatling:test -Psmoke \
  "-Dperf.auth.token=eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9..."

# Use different YAML file without changing profiles
mvn gatling:test \
  "-Dperf.test.cases.file=src/test/resources/test-cases/custom-regression.yaml"

# Combine multiple overrides
mvn gatling:test -Pload \
  "-Dperf.base.url=https://api.staging.com" \
  "-Dperf.users=100" \
  "-Dperf.duration=300" \
  "-Dperf.auth.token=eyJhbG..."
```

### Priority Order

Values are resolved in this order (highest to lowest):

1. **CLI `-D` flags** — `-Dperf.users=100`
2. **Environment variables** — `PERF_TEST_BASE_URL=...`
3. **YAML file values** — `loadProfile.users: 50`

Applied overrides are logged at startup:

```
INFO  Applied 3 CLI override(s):
INFO    perf.base.url = https://api.staging.com
INFO    perf.users = 100
INFO    perf.auth.token = eyJhbG...
```

---

## Test Types Explained

### 1. Smoke Test
**Purpose:** Quick sanity check before deployment

**Configuration:**
```yaml
load:
  type: "constant"
  users: 2
  steadyDuration: 10
```

**When to run:** Before every deployment, after code changes

### 2. Load Test
**Purpose:** Simulates expected production load

**Configuration:**
```yaml
load:
  type: "ramp"
  users: 100
  rampUpDuration: 30
  steadyDuration: 300
  rampDownDuration: 30
```

**When to run:** Regular testing, before releases

### 3. Stress Test
**Purpose:** Find the breaking point

**Configuration:**
```yaml
load:
  type: "stress"
  users: 500
  rampUpDuration: 60
  steadyDuration: 120
```

**When to run:** Capacity planning, before high-traffic events

### 4. Spike Test
**Purpose:** Test sudden traffic bursts

**Configuration:**
```yaml
load:
  type: "spike"
  users: 200
  rampUpDuration: 5
  steadyDuration: 60
```

**When to run:** Testing resilience, after incidents

### 5. Soak Test
**Purpose:** Find memory leaks and degradation

**Configuration:**
```yaml
load:
  type: "constant"
  users: 50
  steadyDuration: 3600  # 1 hour
```

**When to run:** Before major releases, weekly

---

## Lifecycle Hooks (beforeSuite/afterSuite)

Run setup/teardown logic before or after your test suite — like generating OAuth tokens, warming up the cache, or cleaning up test data.

### YAML Configuration

Add a `lifecycle` section to your test case YAML:

```yaml
testSuite:
  name: "My Test Suite"

  lifecycle:
    # Run ONCE before any virtual users start
    beforeSuite:
      - name: "Generate OAuth Token"
        method: POST
        url: https://auth.example.com/oauth/token
        headers:
          Content-Type: application/x-www-form-urlencoded
        body: "client_id=xxx&client_secret=yyy&grant_type=client_credentials"
        extractors:
          - jsonPath: $.access_token
            variable: authToken
        storeAs: header  # Auto-stores as Authorization: Bearer <token>
        retryCount: 3
        retryDelayMs: 2000

      - name: "Warm Up Health Check"
        method: GET
        url: /api/health
        optional: true  # Won't fail test if this fails

    # Run AFTER all virtual users complete (shutdown hook)
    afterSuite:
      - name: "Cleanup Test Data"
        method: DELETE
        url: https://api.example.com/api/test-data/cleanup
        headers:
          Authorization: "Bearer ${authToken}"
        optional: true
```

### Hook Fields

| Field | Type | Description |
|-------|------|-------------|
| `name` | string | Hook name (for logging) |
| `method` | string | HTTP method (GET, POST, PUT, DELETE, PATCH) |
| `url` | string | URL (relative to base URL for relative paths) |
| `headers` | map | HTTP headers |
| `body` | string | Request body |
| `queryParameters` | map | URL query parameters |
| `extractors` | list | Extract values from response |
| `storeAs` | string | `header` = auto-store as auth token, or custom variable name |
| `optional` | boolean | If `true`, hook failure won't block the test |
| `retryCount` | int | Number of retries on failure |
| `retryDelayMs` | int | Delay between retries (ms) |

### Extractors

Extract values from response body or headers:

```yaml
extractors:
  - jsonPath: $.access_token    # JSON path to extract
    variable: authToken          # Variable name to store

  - header: X-Request-Id         # Response header to extract
    variable: requestId
```

### Using Extracted Values in Test Cases

Values extracted in `beforeSuite` are available in all test cases via `${variableName}`:

```yaml
testCases:
  - name: "Create Order"
    method: POST
    url: /api/orders
    headers:
      Authorization: "Bearer ${authToken}"  # From beforeSuite
    body: '{"itemId": "123"}'
```

### Use Cases

| Scenario | beforeSuite | afterSuite |
|----------|-------------|------------|
| OAuth2 token | POST to auth endpoint, extract token | — |
| API key rotation | GET new API key | DELETE old key |
| Test data setup | POST seed data | DELETE test data |
| Cache warm-up | GET critical endpoints | — |
| Rate limit reset | — | Wait for rate limit reset |

---

## OpenCode Agent Integration

This framework includes a custom **OpenCode agent** for AI-assisted performance testing.

### What is OpenCode?

OpenCode is an open-source AI coding agent that runs in your terminal. This framework includes:

- **Agent**: `perf-test` - Specialized for performance testing workflows
- **Tools**: Custom tools for planning, writing, running, and reporting tests
- **Skill**: `gatling-framework` - Teaches the agent about this framework

### Setup

1. Install OpenCode:
   ```bash
   curl -fsSL https://opencode.ai/install | bash
   ```

2. Navigate to the framework directory:
   ```bash
   cd gatling-framework
   ```

3. Run OpenCode:
   ```bash
   opencode
   ```

### Using the Agent

The agent can help you:

1. **Plan tests**: Analyze your API and suggest test strategies
2. **Write test cases**: Generate YAML test case files
3. **Execute tests**: Run performance tests with proper configuration
4. **Analyze results**: Parse and summarize Gatling reports

Example conversation:
```
You: Plan a load test for my e-commerce API
Agent: [Analyzes API, suggests endpoints, creates test strategy]

You: Generate the YAML test cases
Agent: [Creates smoke-test-cases.yaml with your endpoints]

You: Run the smoke test
Agent: [Executes mvn gatling:test -Pconfig-smoke]

You: Show me the results
Agent: [Parses report and summarizes key metrics]
```

### Custom Tools

| Tool | Purpose |
|------|---------|
| `perf-plan` | Analyze API and suggest test strategy |
| `perf-write-test` | Generate YAML test case file |
| `perf-run` | Execute Gatling test |
| `perf-report` | Parse and summarize results |

### CI/CD Independence

The agent is **optional** - all tests run independently via Maven:
```bash
# No agent needed
mvn gatling:test -Pconfig-smoke
```

The YAML test cases created by the agent are standard files that work in any CI/CD pipeline.

---

## Understanding Reports

After each test, Gatling generates an HTML report in `target/gatling/results/`.

### Report Sections:

1. **Statistics Overview**
   - Total requests
   - Successful/Failed requests
   - Response time percentiles (p50, p75, p95, p99)

2. **Response Time Distribution**
   - Chart showing response time spread
   - Helps identify outliers

3. **Response Time Percentiles**
   - p50: 50% of requests faster than this
   - p95: 95% of requests faster than this
   - p99: 99% of requests faster than this

4. **Active Users Over Time**
   - Shows concurrent users during test
   - Helps correlate performance with load

5. **Requests per Second**
   - Throughput over time
   - Identifies bottlenecks

### Reading the Report:

| Metric | Good | Warning | Bad |
|--------|------|---------|-----|
| Response Time (p95) | < 500ms | 500ms - 2s | > 2s |
| Success Rate | > 99% | 95% - 99% | < 95% |
| Requests/sec | Depends on your app | - | - |

### Saving Reports:

Reports are saved in `target/gatling/results/`. You can:
1. Open `index.html` in a browser
2. Archive them in GitLab as artifacts
3. Export to external monitoring tools (InfluxDB, Grafana)

---

## CI/CD Integration

### GitLab CI/CD

The pipeline is configured in `.gitlab-ci.yml` and includes:

#### Stages:
1. **build** - Compile and prepare
2. **test** - Run unit tests
3. **performance** - Run load tests
4. **report** - Generate reports

#### Setting Up:

1. **Push Your Code:**
   ```bash
   git add .
   git commit -m "Add performance tests"
   git push origin main
   ```

2. **Pipeline Runs Automatically!**

#### Manual Trigger:

1. Go to CI/CD → Pipelines
2. Click "Run Pipeline"
3. Select branch
4. Click "Run"

#### Scheduled Runs:

```yaml
# In .gitlab-ci.yml
workflow:
  rules:
    - if: $CI_PIPELINE_SOURCE == "schedule"
```

Set up schedules in GitLab:
1. Go to CI/CD → Schedules
2. Click "New Schedule"
3. Set cron: `0 2 * * *` (daily at 2 AM)
4. Set branch: `main`

### Running Tests in CI/CD

```bash
# The pipeline will run:
# 1. Build (automatic)
# 2. Unit tests (automatic)
# 3. Smoke test (automatic on main)
# 4. Load test (manual trigger)
# 5. Stress test (manual trigger)
```

### Viewing Reports in GitLab

1. Go to CI/CD → Jobs
2. Click on a completed job
3. Click "Browse" under Job artifacts
4. Navigate to `gatling/results/`
5. Download `index.html`

---

## Advanced Configuration

### Custom Injection Profiles

```java
// Step injection
setUp(
    scenario.injectOpen(
        incrementUsersPerSec(10)  // Start with 10 users/sec
            .times(5)              // 5 times
            .eachLevelLasting(10)  // 10 seconds each
            .startingFrom(10)     // Start from 10 users/sec
            .separatedByRampsLasting(10)  // 10 second ramps
            .lastLevelLasting(30)  // Last level for 30 seconds
    )
);
```

### Multiple Scenarios with Weights

```java
setUp(
    scenario1.injectOpen(rampUsers(100).during(60)).protocols(http),
    scenario2.injectOpen(rampUsers(50).during(60)).protocols(http),
    scenario3.injectOpen(rampUsers(25).during(60)).protocols(http)
).protocols(http);
```

### Custom Headers

```java
HttpProtocolBuilder httpProtocol = http
    .baseUrl(config.getEnvironment().getBaseUrl())
    .header("Authorization", "Bearer " + token)
    .header("X-Request-ID", UUID.randomUUID().toString())
    .header("X-Correlation-ID", UUID.randomUUID().toString())
    .acceptHeader("application/json")
    .contentTypeHeader("application/json");
```

### JSON Body Requests

```java
exec(
    http("Create Order")
        .post("/api/orders")
        .body(StringBody("""
            {
                "productId": ${productId},
                "quantity": ${quantity},
                "shippingAddress": {
                    "street": "${street}",
                    "city": "${city}",
                    "zip": "${zip}"
                }
            }
            """))
        .check(status().is(201))
        .check(jsonPath("$.orderId").saveAs("orderId"))
);
```

### Checks and Assertions

```java
// Response checks
.check(status().is(200))
.check(jsonPath("$.name").is("Expected Name"))
.check(jsonPath("$.items").count().gt(0))
.check(header("X-Response-Time").saveAs("responseTime"))

// Global assertions
setUp(scenario).protocols(http).assertions(
    global().responseTime().max().lt(5000),  // Max 5 seconds
    global().successfulRequests().percent().gt(95.0),  // 95% success
    forAll().requestsPerSec().gt(10.0)  // At least 10 req/sec
);
```

---

## Troubleshooting

### Common Issues:

#### 1. "java.lang.UnsupportedClassVersionError"
**Cause:** Wrong Java version
**Fix:** Install Java 17+ and set JAVA_HOME

```bash
# Check Java version
java -version

# Set JAVA_HOME (Linux/Mac)
export JAVA_HOME=/path/to/java17

# Set JAVA_HOME (Windows)
set JAVA_HOME=C:\Program Files\Java\jdk-17
```

#### 2. "Could not find or load main class"
**Cause:** Compilation failed
**Fix:** Clean and rebuild

```bash
./mvnw clean compile
./mvnw gatling:test
```

#### 3. "Connection refused"
**Cause:** Target server not running
**Fix:** Start your application first

```bash
# Check if server is running
curl http://localhost:8080/health
```

#### 4. "Too many open files"
**Cause:** OS limit reached
**Fix:** Increase file descriptor limit

```bash
# Linux/Mac
ulimit -n 65535

# Windows
# Adjust in Registry or use PowerShell as Admin
```

#### 5. "OutOfMemoryError"
**Cause:** Not enough JVM memory
**Fix:** Increase heap size

```bash
export MAVEN_OPTS="-Xmx4g -Xms2g"
./mvnw gatling:test
```

#### 6. Simulation not found
**Cause:** Wrong simulation class name
**Fix:** Use fully qualified class name

```bash
./mvnw gatling:test -Dgatling.simulationClass=com.performance.simulations.examples.LoadTestSimulation
```

---

## FAQ

### Q: How many virtual users can Gatling simulate?
**A:** Depends on your machine:
- 4GB RAM: ~1,000 users
- 8GB RAM: ~5,000 users
- 16GB RAM: ~10,000+ users

### Q: Can I run tests against production?
**A:** Yes, but be careful! Start with low user counts and gradually increase.

### Q: How do I test authentication?
**A:** Use feeders or environment variables:

```java
// From environment
String token = System.getenv("AUTH_TOKEN");

// From CSV feeder
.feed(csvFeeder)
.exec(
    http("Login")
        .post("/auth/login")
        .body(StringBody("{\"user\":\"${username}\",\"pass\":\"${password}\"}"))
        .check(status().is(200))
);
```

### Q: Can I test WebSocket/gRPC?
**A:** Yes! Gatling Community Edition supports:
- HTTP/HTTPS
- WebSocket
- gRPC
- JMS (Java Message Service)
- MQTT (IoT)

### Q: How do I integrate with monitoring tools?
**A:** Export metrics to external tools:
- InfluxDB + Grafana (recommended)
- Prometheus
- Custom CSV export

### Q: Is this completely free?
**A:** Yes! This framework uses only Gatling Community Edition, which is 100% free and open source. No paid license required.

### Q: What's the difference between Community and Enterprise?
**A:** Community Edition has everything you need for performance testing. Enterprise adds:
- Web UI for managing tests
- Real-time dashboards
- Team collaboration features
- Managed cloud infrastructure

**This framework uses only Community Edition features.**

---

## Resources

### Official Documentation
- [Gatling Documentation](https://docs.gatling.io/)
- [Gatling Java SDK](https://docs.gatling.io/tutorials/test-as-code/java-jvm/)
- [Gatling Maven Plugin](https://docs.gatling.io/integrations/build-tools/maven-plugin/)

### Learning Resources
- [Gatling Quickstart](https://gatling.io/quickstart/)
- [Gatling Best Practices](https://docs.gatling.io/guides/)
- [Sample Projects](https://github.com/gatling/gatling-maven-plugin-demo-java)

### Community
- [Gatling Community Forum](https://community.gatling.io/)
- [Gatling GitHub](https://github.com/gatling)
- [Gatling Slack](https://gatling.herokuapp.com/)

---

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests
5. Submit a pull request

---

## License

This project is licensed under the MIT License - see the LICENSE file for details.

---

## Support

- **Issues:** Create a GitHub issue
- **Questions:** Use Stack Overflow with tag `gatling`
- **Community:** Join the Gatling Community Forum

---

**Happy Performance Testing!** 🚀

*Built with care for the performance testing community - 100% Free & Open Source*
