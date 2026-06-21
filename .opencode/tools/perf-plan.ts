import { tool } from "@opencode-ai/plugin"

export default tool({
  description: "Analyze API endpoints and suggest a performance test strategy. Provide an OpenAPI spec URL or describe the API manually.",
  args: {
    apiUrl: tool.schema.string().optional().describe("URL to OpenAPI/Swagger spec (optional)"),
    apiDescription: tool.schema.string().optional().describe("Manual description of API endpoints (optional)"),
    testType: tool.schema.string().optional().describe("Test type focus: smoke, load, stress, spike, soak (default: all)"),
  },
  async execute(args, context) {
    const { apiUrl, apiDescription, testType } = args
    
    let analysis = "# Performance Test Strategy\n\n"
    
    if (apiUrl) {
      analysis += `## API Source: ${apiUrl}\n\n`
      analysis += "Use the webfetch tool to retrieve the OpenAPI spec, then analyze endpoints.\n\n"
    }
    
    if (apiDescription) {
      analysis += `## API Description\n${apiDescription}\n\n`
    }
    
    analysis += `## Recommended Test Types\n\n`
    
    const testTypes = testType ? [testType] : ["smoke", "load", "stress", "spike", "soak"]
    
    for (const type of testTypes) {
      switch (type) {
        case "smoke":
          analysis += `### Smoke Test
- **Purpose**: Validate critical paths work
- **Load**: 1-5 users, 1 iteration
- **Duration**: < 1 minute
- **Focus**: Health checks, authentication, core CRUD
\n`
          break
        case "load":
          analysis += `### Load Test
- **Purpose**: Validate expected traffic handling
- **Load**: Ramp to expected peak (e.g., 50-100 users)
- **Duration**: 5-30 minutes
- **Focus**: Response times under normal load
\n`
          break
        case "stress":
          analysis += `### Stress Test
- **Purpose**: Find breaking point
- **Load**: Ramp beyond expected peak (e.g., 200+ users)
- **Duration**: 10-30 minutes
- **Focus**: Error rates, degradation patterns
\n`
          break
        case "spike":
          analysis += `### Spike Test
- **Purpose**: Test resilience to sudden bursts
- **Load**: Normal -> 5x burst -> Normal
- **Duration**: 5-10 minutes
- **Focus**: Recovery time, rate limiting behavior
\n`
          break
        case "soak":
          analysis += `### Soak Test
- **Purpose**: Find memory leaks and degradation
- **Load**: Constant expected load
- **Duration**: 1-4 hours
- **Focus**: Memory usage, response time drift
\n`
          break
      }
    }
    
    analysis += `## Next Steps\n\n`
    analysis += `1. Create YAML test case file in \`src/test/resources/test-cases/\`\n`
    analysis += `2. Define endpoints with weights and think times\n`
    analysis += `3. Run with: \`mvn gatling:test -Pconfig-<type>\`\n`
    analysis += `4. Review report in \`target/gatling/\`\n`
    
    return analysis
  },
})
