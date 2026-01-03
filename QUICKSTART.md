# AI Exploratory Testing - Quick Start Guide

## 🎯 3-Minute Quick Start

### Step 1: Run the Demo

```bash
# Clone and build
mvn clean install

# Run AI exploration test
mvn test -Dtest=AIExploratoryTest#testBasicExploration
```

### Step 2: View Results

After the test runs, open:
```
target/ai-exploration/reports/report.html
```

This shows:
- 📊 Interactive flow diagram
- 🗺️ All discovered screens
- 💡 UX feedback with severity ratings
- ⚠️ Broken paths and issues

### Step 3: Customize for Your App

Create your own test:

```java
@Test
public void exploreMyApp() {
    // 1. Navigate to your app
    driver.get("https://your-app.com");
    
    // 2. Create explorer
    AIExplorer explorer = new AIExplorer(driver, new MockAIService());
    explorer.setMaxActions(20);
    
    // 3. Set your goal
    String goal = "Test the checkout process and find any usability issues";
    
    // 4. Explore!
    ExplorationResult result = explorer.explore(goal);
    
    // 5. Generate reports
    new FlowMapGenerator().exportAll(
        result.getFlowMap(),
        result.getUxFeedback(),
        "target/my-app-reports/"
    );
    
    // 6. Verify
    System.out.println(result.getSummary());
    assert result.getFlowMap().getBrokenPaths().size() == 0;
}
```

## 🎮 Control the AI Explorer

### Set Exploration Limits

```java
explorer.setMaxActions(30);  // Stop after 30 actions
```

### Define Goals

```java
// General exploration
explorer.explore("Explore all features");

// Specific task
explorer.explore("Test login with valid and invalid credentials");

// User journey
explorer.explore("Complete a purchase from product search to checkout");

// Bug hunting
explorer.explore("Find broken links and error states");
```

### Configure Screenshots

```java
explorer.setScreenshotDirectory("target/custom-screenshots/");
```

## 📊 Understanding the Output

### Flow Map Colors

- 🟢 **Green**: Entry point (where exploration started)
- ⚪ **White**: Normal screens
- 🔴 **Red**: Broken paths (dead ends, errors)

### UX Feedback Types

| Type | Meaning | Severity |
|------|---------|----------|
| `BROKEN_FLOW` | User stuck, no way forward | 8-10 |
| `TOO_MANY_STEPS` | Inefficient flow | 6-8 |
| `UNCLEAR_CTA` | Confusing buttons/links | 5-7 |
| `CONFUSION` | User uncertain about action | 5-7 |
| `POSITIVE` | Good UX, clear flow | 1-3 |

### Reading the Summary

```
📊 EXPLORATION STATISTICS:
   • Total screens discovered: 8     ← Unique pages found
   • Total transitions: 12           ← Navigation actions taken
   • Broken paths: 1                 ← Problems found

🗺️ SCREEN MAP:
   [login] http://app.com/login     ← Screen type and URL
      🔄 Visited 2 times             ← Indicates possible loop

💡 UX FEEDBACK:
   UNCLEAR_CTA (Severity: 6/10)     ← Issue type and severity
   └─ CTAs are unclear...           ← Human-readable description
      Suggestions:                  ← Actionable improvements
         • Add clear labels...
```

## 🔧 Advanced Usage

### Access Flow Map Programmatically

```java
ExplorationResult result = explorer.explore();
FlowMap map = result.getFlowMap();

// Check for issues
if (!map.getBrokenPaths().isEmpty()) {
    System.out.println("⚠️ Found broken paths:");
    for (String nodeId : map.getBrokenPaths()) {
        FlowNode node = map.getNode(nodeId);
        System.out.println("  - " + node.getUrl() + ": " + node.getBrokenReason());
    }
}

// Analyze coverage
System.out.println("Discovered " + map.getTotalNodes() + " screens");
System.out.println("Entry points: " + map.getEntryPoints().size());
```

### Filter UX Feedback

```java
// Get critical issues only
List<UXFeedback> critical = result.getUxFeedback().stream()
    .filter(f -> f.getSeverityLevel() >= 7)
    .collect(Collectors.toList());

// Get by type
List<UXFeedback> brokenFlows = result.getUxFeedback().stream()
    .filter(f -> f.getFeedbackType() == UXFeedback.FeedbackType.BROKEN_FLOW)
    .collect(Collectors.toList());
```

### Direct Screen Analysis

```java
// Analyze current screen without exploration
ScreenAnalyzer analyzer = new ScreenAnalyzer(driver);
ScreenContext context = analyzer.captureScreenContext();

AIService ai = new MockAIService();
ScreenUnderstanding understanding = ai.analyzeScreen(context);

System.out.println("Purpose: " + understanding.getScreenPurpose());
System.out.println("Primary Goal: " + understanding.getPrimaryGoal());
System.out.println("CTAs found: " + understanding.getCtaElements().size());
```

## 🚨 Common Issues

### Issue: "Max actions reached"
**Solution**: Increase limit
```java
explorer.setMaxActions(50);  // Default is 50
```

### Issue: "Stuck or error state"
**Meaning**: AI detected a dead end or error page
**Check**: Look in reports for broken paths and their reasons

### Issue: "No viable next action"
**Meaning**: No clickable elements or all already visited
**This is normal**: Indicates complete exploration of reachable areas

## 📈 CI/CD Integration

### Run in Headless Mode

```bash
mvn test -Dtest=AIExploratoryTest -Dheadless=true
```

### Generate Reports in Pipeline

```yaml
# .github/workflows/ai-testing.yml
- name: Run AI Exploratory Tests
  run: mvn test -Dtest=AIExploratoryTest

- name: Upload Reports
  uses: actions/upload-artifact@v2
  with:
    name: ai-exploration-reports
    path: target/ai-exploration/reports/
```

### Assert on Quality Gates

```java
@Test
public void ensureNoBrokenPaths() {
    ExplorationResult result = explorer.explore();
    
    // Fail if broken paths found
    assertEquals(0, result.getFlowMap().getBrokenPaths().size(),
        "Found broken paths in application");
    
    // Fail if critical UX issues
    long criticalIssues = result.getUxFeedback().stream()
        .filter(f -> f.getSeverityLevel() >= 8)
        .count();
    assertEquals(0, criticalIssues, "Found critical UX issues");
}
```

## 🎓 Learning Resources

1. **Examples**: Check `src/test/java/com/test/qa/test/examples/`
2. **Models**: Review `src/main/java/com/test/qa/ai/models/`
3. **Reports**: Study generated HTML reports to understand outputs
4. **Logs**: Enable debug logging in `log4j.properties`

## 💡 Pro Tips

1. **Start Small**: Begin with `maxActions=10` to understand behavior
2. **Clear Goals**: Specific goals lead to better exploration
3. **Review Reports**: HTML reports are interactive and detailed
4. **Iterate**: Run multiple times with different starting points
5. **Combine**: Mix AI exploration with traditional tests

## 🆘 Need Help?

1. Run the example: `AIExplorerExample.java`
2. Check the comprehensive README.md
3. Review test output and logs
4. Examine generated reports

---

**Ready to explore? Run your first test now! 🚀**

```bash
mvn test -Dtest=AIExploratoryTest#testBasicExploration
```
