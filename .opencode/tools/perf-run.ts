import { tool } from "@opencode-ai/plugin"

export default tool({
  description: "Execute a Gatling performance test using Maven",
  args: {
    profile: tool.schema.string().optional().describe("Maven profile: config-smoke, config-load, config-stress, config-spike, config-soak"),
    testCasesFile: tool.schema.string().optional().describe("Path to YAML test cases file (overrides profile)"),
    environment: tool.schema.string().optional().describe("Override environment (TEST_ENVIRONMENT env var)"),
    baseUrl: tool.schema.string().optional().describe("Override base URL (PERF_TEST_BASE_URL env var)"),
    users: tool.schema.number().optional().describe("Override user count (PERF_TEST_USERS env var)"),
    tags: tool.schema.string().optional().describe("Filter test cases by tags (TEST_TAGS env var)"),
    dryRun: tool.schema.boolean().optional().describe("Validate config without running tests"),
  },
  async execute(args, context) {
    const { profile, testCasesFile, environment, baseUrl, users, tags, dryRun } = args
    
    let command = "mvn gatling:test"
    const envVars = []
    
    if (profile && !testCasesFile) {
      command += ` -P${profile}`
    } else if (testCasesFile) {
      command += ` "-Dgatling.simulationClass=com.performance.framework.simulation.ConfigDrivenSimulation"`
      command += ` "-Dtest.cases.file=${testCasesFile}"`
    } else {
      // Default to config-smoke
      command += ` -Pconfig-smoke`
    }
    
    if (environment) envVars.push(`TEST_ENVIRONMENT=${environment}`)
    if (baseUrl) envVars.push(`PERF_TEST_BASE_URL=${baseUrl}`)
    if (users) envVars.push(`PERF_TEST_USERS=${users}`)
    if (tags) envVars.push(`TEST_TAGS=${tags}`)
    
    if (envVars.length > 0) {
      command = envVars.join(" ") + " " + command
    }
    
    if (dryRun) {
      return `# Dry Run - Command to execute:\n\n\`\`\`\n${command}\n\`\`\`\n\nThis would run in directory: ${context.worktree}`
    }
    
    return `# Execute Test\n\nRun this command in your terminal:\n\n\`\`\`\n${command}\n\`\`\`\n\nOr use the bash tool to execute it directly.`
  },
})
