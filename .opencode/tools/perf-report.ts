import { tool } from "@opencode-ai/plugin"

export default tool({
  description: "Parse and summarize Gatling test results from HTML or log files",
  args: {
    reportPath: tool.schema.string().optional().describe("Path to Gatling report directory (default: target/gatling/)"),
    simulationLog: tool.schema.string().optional().describe("Path to specific simulation.log file"),
    format: tool.schema.string().optional().describe("Output format: summary, detailed, json (default: summary)"),
  },
  async execute(args, context) {
    const { reportPath, simulationLog, format = "summary" } = args
    
    const basePath = reportPath || "target/gatling"
    
    let report = "# Gatling Test Results\n\n"
    
    if (simulationLog) {
      report += `## Simulation Log: ${simulationLog}\n\n`
      report += "Parse the simulation.log file to extract:\n"
      report += "- Request counts (OK/KO)\n"
      report += "- Response time distribution\n"
      report += "- Error details\n\n"
    } else {
      report += `## Report Directory: ${basePath}\n\n`
      report += "Look for:\n"
      report += "- `index.html` - Interactive HTML report\n"
      report += "- `simulation.log` - Raw test data\n"
      report += "- `js/global_stats.json` - Machine-readable stats\n\n"
    }
    
    if (format === "summary") {
      report += `## Key Metrics to Extract\n\n`
      report += `| Metric | Description |\n`
      report += `|--------|-------------|\n`
      report += `| Request Count | Total requests sent |\n`
      report += `| Mean Response Time | Average response time (ms) |\n`
      report += `| 50th Percentile | Median response time |\n`
      report += `| 95th Percentile | 95% of requests faster than this |\n`
      report += `| 99th Percentile | 99% of requests faster than this |\n`
      report += `| Throughput | Requests per second |\n`
      report += `| Error Rate | Percentage of failed requests |\n\n`
    }
    
    report += `## Common Issues to Check\n\n`
    report += `1. **High 99th percentile**: Indicates tail latency issues\n`
    report += `2. **Increasing response times**: Possible memory leak or resource exhaustion\n`
    report += `3. **Error rate > 1%**: System under stress or misconfigured\n`
    report += `4. **Low throughput**: Bottleneck in system under test\n\n`
    
    report += `## Recommendations\n\n`
    report += `1. Compare results across test runs\n`
    report += `2. Check application logs during test window\n`
    report += `3. Monitor system resources (CPU, memory, network)\n`
    report += `4. Review database query performance\n`
    
    return report
  },
})
