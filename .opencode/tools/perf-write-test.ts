import { tool } from "@opencode-ai/plugin"
import path from "path"

export default tool({
  description: "Generate a YAML test case file for Gatling performance tests",
  args: {
    fileName: tool.schema.string().describe("Name for the test case file (e.g., 'smoke-test-cases')"),
    testType: tool.schema.string().describe("Test type: smoke, load, stress, spike, soak"),
    environment: tool.schema.string().optional().describe("Target environment (default: development)"),
    endpoints: tool.schema.string().describe("JSON array of endpoint definitions, e.g., '[{\"name\":\"Get Products\",\"method\":\"GET\",\"url\":\"/api/products\",\"weight\":40}]'"),
    loadUsers: tool.schema.number().optional().describe("Number of users for the load profile"),
    loadDuration: tool.schema.number().optional().describe("Duration in seconds for the load profile"),
  },
  async execute(args, context) {
    const { fileName, testType, environment = "development", endpoints, loadUsers, loadDuration } = args
    
    let parsedEndpoints
    try {
      parsedEndpoints = JSON.parse(endpoints)
    } catch (e) {
      return `Error: Invalid JSON in endpoints parameter: ${e}`
    }
    
    // Generate load profile based on test type
    let loadProfile = ""
    switch (testType) {
      case "smoke":
        loadProfile = `
  loadProfile:
    type: atonce
    users: 2`
        break
      case "load":
        loadProfile = `
  loadProfile:
    type: staged
    stages:
      - users: ${Math.floor((loadUsers || 50) * 0.2)}
        duration: 30
      - users: ${loadUsers || 50}
        duration: ${loadDuration || 120}
      - users: ${Math.floor((loadUsers || 50) * 0.2)}
        duration: 30`
        break
      case "stress":
        loadProfile = `
  loadProfile:
    type: stress
    users: ${(loadUsers || 50) * 4}
    rampUpDuration: 120
    usersPerSecond: 5
    steadyDuration: ${loadDuration || 300}
    rampDownDuration: 60`
        break
      case "spike":
        loadProfile = `
  loadProfile:
    type: spike
    users: ${Math.floor((loadUsers || 20) * 0.5)}
    spikeMultiplier: 5
    rampUpDuration: 30
    usersPerSecond: 2
    steadyDuration: ${loadDuration || 120}`
        break
      case "soak":
        loadProfile = `
  loadProfile:
    type: constant
    usersPerSecond: 2
    steadyDuration: ${loadDuration || 3600}`
        break
      default:
        loadProfile = `
  loadProfile:
    type: constant
    usersPerSecond: 1
    steadyDuration: 60`
    }
    
    // Generate test cases from endpoints
    let testCases = ""
    for (const ep of parsedEndpoints) {
      testCases += `
    - name: "${ep.name}"
      method: ${ep.method}
      url: ${ep.url}${ep.body ? `\n      body: '${JSON.stringify(ep.body)}'` : ""}${ep.queryParameters ? `\n      queryParameters:\n${Object.entries(ep.queryParameters).map(([k, v]) => `        ${k}: "${v}"`).join("\n")}` : ""}
      expectedStatus: [${ep.expectedStatus || 200}]
      weight: ${ep.weight || 10}
      thinkTime: ${ep.thinkTime || 1}
      tags: [${(ep.tags || [testType]).join(", ")}]`
    }
    
    const yamlContent = `testSuite:
  name: "${fileName.split("-").map(w => w.charAt(0).toUpperCase() + w.slice(1)).join(" ")}"
  description: "Auto-generated ${testType} test cases"
  environment: ${environment}

  defaults:
    thinkTime: 1
    thinkTimeVariance: 0.5
    correlationId: true
    statusCodes: [200]
${loadProfile}

  testCases:${testCases}
`
    
    const filePath = path.join(context.worktree, "src/test/resources/test-cases", `${fileName}.yaml`)
    
    // Note: This generates the content. The actual file writing uses the write tool.
    return `# Generated YAML Test Cases\n\nFile location: \`${filePath}\`\n\n\`\`\`yaml\n${yamlContent}\`\`\`\n\nTo use this file:\n1. Save to: src/test/resources/test-cases/${fileName}.yaml\n2. Run: \`mvn gatling:test "-Dgatling.simulationClass=com.performance.framework.simulation.ConfigDrivenSimulation" "-Dtest.cases.file=src/test/resources/test-cases/${fileName}.yaml"\``
  },
})
