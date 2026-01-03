# 🤖 AI-Powered Exploratory Testing Framework

An intelligent test automation framework that uses AI to understand web applications semantically, explore flows dynamically, and provide human-style UX feedback.

## 🌟 What This Framework Does

This framework extends traditional Selenium test automation with **AI-powered exploratory testing** capabilities:

### ✅ **AI Exploratory Tester**
- Captures screenshots and accessibility trees
- Understands screen semantics (login, list, detail, error pages)
- Identifies CTAs and their importance
- Decides next actions dynamically
- Explores unknown flows intelligently
- Detects loops and abnormal exits
- Stops when stuck or goal is reached

### ✅ **Flow Map Generator**
- Automatically creates interactive flow diagrams
- Identifies entry points and exit points
- Detects broken navigation paths
- Exports to multiple formats:
  - HTML reports (with embedded diagrams)
  - Mermaid diagrams
  - Graphviz (DOT)
  - JSON

### ✅ **Human-Style UX Feedback**
- "User feels stuck here"
- "Too many steps to complete task"
- "CTA unclear"
- "Good flow - clear purpose"
- Severity ratings and improvement suggestions

---

## 📚 Table of Contents

1. [Quick Start](#-quick-start)
2. [Architecture](#-architecture)
3. [Usage Examples](#-usage-examples)
4. [API Reference](#-api-reference)
5. [Configuration](#-configuration)
6. [Real AI Integration](#-integrating-real-ai)
7. [Example Output](#-example-output)

---

## 🚀 Quick Start

### Prerequisites
- Java 11+
- Maven 3.6+
- Chrome/Firefox browser

### Installation

1. Clone the repository:
```bash
git clone <repository-url>
cd ui-automation-training
```

2. Install dependencies:
```bash
mvn clean install
```

3. Run the example test:
```bash
mvn test -Dtest=AIExploratoryTest
```

### Your First AI Exploration

```java
import com.test.qa.ai.explorer.AIExplorer;
import com.test.qa.ai.service.impl.MockAIService;
import org.openqa.selenium.WebDriver;

// 1. Setup
WebDriver driver = new ChromeDriver();
driver.get("http://your-app.com");

// 2. Create AI Explorer
AIExplorer explorer = new AIExplorer(driver, new MockAIService());
explorer.setMaxActions(20);

// 3. Start exploring!
ExplorationResult result = explorer.explore(
    "Explore the application and identify all main features"
);

// 4. Generate reports
FlowMapGenerator generator = new FlowMapGenerator();
generator.exportAll(result.getFlowMap(), result.getUxFeedback(), "target/reports/");

// 5. View results
System.out.println(result.getSummary());
```

---

## 🏗️ Architecture

### Core Components

```
┌─────────────────────────────────────────────────────────────┐
│                      AI Explorer                            │
│  • Orchestrates exploration                                 │
│  • Manages flow map                                         │
│  • Collects UX feedback                                     │
└────────────┬────────────────────────────────────────────────┘
             │
             ├─► Screen Analyzer
             │   • Captures screenshots
             │   • Builds accessibility tree
             │   • Extracts page metadata
             │
             ├─► AI Service (Interface)
             │   ├─► MockAIService (Rule-based)
             │   ├─► OpenAIService (GPT-4V)
             │   └─► ClaudeService (Anthropic)
             │
             └─► Flow Map Generator
                 • Creates visual diagrams
                 • Exports multiple formats
                 • Generates HTML reports
```

### Key Classes

| Class | Purpose |
|-------|---------|
| `AIExplorer` | Main orchestrator for AI-powered exploration |
| `ScreenAnalyzer` | Captures screenshots and accessibility trees |
| `AIService` | Interface for AI providers |
| `MockAIService` | Rule-based AI for testing (no API needed) |
| `FlowMapGenerator` | Creates flow diagrams and reports |
| `ScreenContext` | Encapsulates current screen state |
| `ScreenUnderstanding` | AI's interpretation of the screen |
| `ExplorationAction` | Next action decided by AI |
| `FlowMap` | Graph of discovered screens and transitions |
| `UXFeedback` | Human-readable UX insights |

---

## 💡 Usage Examples

### Example 1: Basic Exploration

```java
@Test
public void exploreApplication() {
    // Setup
    AIExplorer explorer = new AIExplorer(driver, new MockAIService());
    explorer.setMaxActions(15);
    
    // Explore
    ExplorationResult result = explorer.explore();
    
    // Verify
    assert result.getFlowMap().getTotalNodes() > 0;
    assert result.getFlowMap().getBrokenPaths().size() == 0;
}
```

### Example 2: Goal-Directed Exploration

```java
@Test
public void testLoginFlow() {
    driver.get("http://app.com/login");
    
    AIExplorer explorer = new AIExplorer(driver, new MockAIService());
    
    ExplorationResult result = explorer.explore(
        "Test login with valid credentials and verify successful authentication"
    );
    
    // Check if login was successful
    boolean foundSecurePage = result.getFlowMap().getNodes().values().stream()
        .anyMatch(node -> node.getUrl().contains("secure"));
    
    assert foundSecurePage : "Should reach secure page after login";
}
```

### Example 3: Direct Screen Analysis

```java
@Test
public void analyzeCurrentScreen() {
    driver.get("http://app.com/page");
    
    ScreenAnalyzer analyzer = new ScreenAnalyzer(driver);
    ScreenContext context = analyzer.captureScreenContext();
    
    // Analyze with AI
    AIService ai = new MockAIService();
    ScreenUnderstanding understanding = ai.analyzeScreen(context);
    
    System.out.println("Purpose: " + understanding.getScreenPurpose());
    System.out.println("CTAs: " + understanding.getCtaElements().size());
    System.out.println("User Experience: " + understanding.getUserExperience());
}
```

### Example 4: Custom Exploration Logic

```java
@Test
public void customExploration() {
    AIExplorer explorer = new AIExplorer(driver, new MockAIService());
    
    // Configure
    explorer.setMaxActions(30);
    explorer.setScreenshotDirectory("target/custom-exploration/");
    explorer.setExplorationGoal("Find and test all form submissions");
    
    // Explore
    ExplorationResult result = explorer.explore();
    
    // Analyze results
    for (UXFeedback feedback : result.getUxFeedback()) {
        if (feedback.getFeedbackType() == UXFeedback.FeedbackType.UNCLEAR_CTA) {
            System.out.println("Found unclear CTA: " + feedback.getMessage());
        }
    }
}
```

### Example 5: Generate All Report Formats

```java
@Test
public void generateComprehensiveReports() {
    AIExplorer explorer = new AIExplorer(driver, new MockAIService());
    ExplorationResult result = explorer.explore();
    
    FlowMapGenerator generator = new FlowMapGenerator();
    
    // Export individual formats
    generator.exportToJson(result.getFlowMap(), "flowmap.json");
    generator.exportToMermaid(result.getFlowMap(), "flowmap.mmd");
    generator.exportToDot(result.getFlowMap(), "flowmap.dot");
    generator.exportToHtmlReport(
        result.getFlowMap(), 
        result.getUxFeedback(), 
        "report.html"
    );
    
    // Or export all at once
    generator.exportAll(
        result.getFlowMap(),
        result.getUxFeedback(),
        "target/all-reports/"
    );
}
```

---

## 📖 API Reference

### AIExplorer

```java
AIExplorer explorer = new AIExplorer(WebDriver driver, AIService aiService);

// Configuration
explorer.setMaxActions(int max);              // Maximum exploration steps
explorer.setExplorationGoal(String goal);     // Set exploration objective
explorer.setScreenshotDirectory(String dir);  // Where to save screenshots

// Execution
ExplorationResult explore();                  // Start with default goal
ExplorationResult explore(String goal);       // Start with custom goal

// Access results
FlowMap getFlowMap();
List<UXFeedback> getUxFeedbackList();
```

### ScreenAnalyzer

```java
ScreenAnalyzer analyzer = new ScreenAnalyzer(WebDriver driver);

// Capture methods
ScreenContext captureScreenContext();         // Full context
String captureScreenshotAsBase64();           // Screenshot only
String saveScreenshot(String filepath);       // Save to file
AccessibilityTree buildAccessibilityTree();   // DOM tree
```

### AIService Interface

```java
interface AIService {
    ScreenUnderstanding analyzeScreen(ScreenContext context);
    
    ExplorationAction decideNextAction(
        ScreenContext context,
        ScreenUnderstanding understanding,
        String goal,
        Set<String> visitedScreens
    );
    
    UXFeedback generateUXFeedback(
        ScreenContext context,
        ScreenUnderstanding understanding,
        FlowNode flowNode
    );
    
    boolean isStuckOrErrorState(
        ScreenContext context,
        ScreenUnderstanding understanding
    );
    
    String generateExplorationSummary(
        FlowMap flowMap,
        List<UXFeedback> feedbackList
    );
}
```

### FlowMapGenerator

```java
FlowMapGenerator generator = new FlowMapGenerator();

// Export methods
void exportToJson(FlowMap flowMap, String filepath);
void exportToMermaid(FlowMap flowMap, String filepath);
void exportToDot(FlowMap flowMap, String filepath);
void exportToHtmlReport(FlowMap flowMap, List<UXFeedback> feedback, String filepath);
void exportAll(FlowMap flowMap, List<UXFeedback> feedback, String outputDir);

// Generate methods
String generateMermaidDiagram(FlowMap flowMap);
String generateDotDiagram(FlowMap flowMap);
```

---

## ⚙️ Configuration

### Browser Configuration

Set browser type via system property:
```bash
mvn test -Dbrowser.type=chrome   # or firefox
mvn test -Dos.type=ubuntu        # or windows
```

### Exploration Parameters

```java
AIExplorer explorer = new AIExplorer(driver, aiService);

// How many actions before stopping
explorer.setMaxActions(50);  // Default: 50

// Where to save screenshots
explorer.setScreenshotDirectory("target/screenshots/");

// What you want to achieve
explorer.setExplorationGoal("Find all checkout flows");
```

### AI Service Selection

```java
// Mock AI (no API needed - rule-based)
AIService ai = new MockAIService();

// OpenAI GPT-4 Vision (requires API key)
AIService ai = new OpenAIService("your-api-key");

// Claude (requires API key)
AIService ai = new ClaudeService("your-api-key");
```

---

## 🔌 Integrating Real AI

The framework uses a `MockAIService` by default (rule-based logic). To integrate real AI:

### Option 1: OpenAI GPT-4 Vision

```java
public class OpenAIService implements AIService {
    private String apiKey;
    
    public OpenAIService(String apiKey) {
        this.apiKey = apiKey;
    }
    
    @Override
    public ScreenUnderstanding analyzeScreen(ScreenContext context) {
        // Prepare prompt
        String prompt = "Analyze this web page screenshot and accessibility tree. " +
                       "What is the purpose of this screen? What should users do here?";
        
        // Call OpenAI API
        String response = callOpenAI(
            prompt,
            context.getScreenshotBase64(),
            context.getAccessibilityTree().toSimplifiedText()
        );
        
        // Parse response into ScreenUnderstanding
        return parseScreenUnderstanding(response);
    }
    
    private String callOpenAI(String prompt, String image, String domTree) {
        // Use OpenAI Java client or HTTP client
        // POST to https://api.openai.com/v1/chat/completions
        // With GPT-4V model and vision capabilities
    }
}
```

### Option 2: Claude (Anthropic)

```java
public class ClaudeService implements AIService {
    private String apiKey;
    
    public ClaudeService(String apiKey) {
        this.apiKey = apiKey;
    }
    
    @Override
    public ScreenUnderstanding analyzeScreen(ScreenContext context) {
        String prompt = buildPrompt(context);
        String response = callClaude(prompt, context.getScreenshotBase64());
        return parseResponse(response);
    }
    
    private String callClaude(String prompt, String image) {
        // Use Anthropic Java SDK
        // https://docs.anthropic.com/claude/reference/
    }
}
```

### Prompt Engineering Tips

```
Analyze this web application screen:

SCREENSHOT: [base64 image]

ACCESSIBILITY TREE:
[Interactive elements list]

TASK:
1. Identify the screen type (login, form, list, detail, error)
2. List all call-to-action elements with importance (1-10)
3. Determine primary user goal on this screen
4. Assess user experience (confused, stuck, guided, etc.)
5. Suggest next exploration action

FORMAT: JSON
{
  "screenPurpose": "...",
  "primaryGoal": "...",
  "ctaElements": [...],
  "userExperience": "...",
  "nextAction": {...}
}
```

---

## 📊 Example Output

### Console Summary

```
╔════════════════════════════════════════════════════════════════╗
║           AI EXPLORATORY TESTING SUMMARY                      ║
╚════════════════════════════════════════════════════════════════╝

📊 EXPLORATION STATISTICS:
   • Total screens discovered: 8
   • Total transitions: 12
   • Entry points: 1
   • Exit points: 2
   • Broken paths: 1
   • Duration: 45 seconds

🗺️  SCREEN MAP:
   [login] http://app.com/login
      🔄 Visited 2 times
   [form] http://app.com/register
   [detail] http://app.com/dashboard
   [error] http://app.com/404
      ⚠️  BROKEN: Dead end - no navigation options

💡 UX FEEDBACK SUMMARY:
   • UNCLEAR_CTA: 3 issue(s)
   • TOO_MANY_STEPS: 1 issue(s)
   • BROKEN_FLOW: 1 issue(s)
   • POSITIVE: 5 issue(s)

🔍 DETAILED FEEDBACK:

   BROKEN_FLOW (Severity: 9/10)
   └─ User feels stuck here - no clear path forward
      URL: http://app.com/404
      Suggestions:
         • Add navigation links or back button

   UNCLEAR_CTA (Severity: 6/10)
   └─ CTAs are unclear or poorly labeled
      URL: http://app.com/dashboard
      Suggestions:
         • Add clear, descriptive labels to all interactive elements
```

### HTML Report

The generated `report.html` includes:
- 📊 Interactive statistics dashboard
- 🗺️ Mermaid flow diagram
- 📱 All discovered screens with screenshots
- 💡 Categorized UX feedback with severity levels
- ✅ Actionable improvement suggestions

### Mermaid Diagram

```mermaid
graph TD
    screen_home(["home\nhttp://app.com"])
    screen_login["login\nhttp://app.com/login"]
    screen_dashboard["dashboard\nhttp://app.com/dashboard"]
    screen_error{"error\nhttp://app.com/404\nBROKEN"}
    
    style screen_home fill:#90EE90
    style screen_error fill:#FFB6C6
    
    screen_home -->|Click Login| screen_login
    screen_login -->|Submit| screen_dashboard
    screen_dashboard -->|Click Invalid Link| screen_error
```

---

## 🧪 Running Tests

```bash
# Run all AI exploratory tests
mvn test -Dtest=AIExploratoryTest

# Run specific test
mvn test -Dtest=AIExploratoryTest#testBasicExploration

# Run with specific browser
mvn test -Dtest=AIExploratoryTest -Dbrowser.type=firefox

# Run standalone example
mvn exec:java -Dexec.mainClass="com.test.qa.test.examples.AIExplorerExample"
```

---

## 📁 Project Structure

```
src/
├── main/java/com/test/qa/
│   ├── ai/
│   │   ├── analyzer/
│   │   │   └── ScreenAnalyzer.java       # Screenshot & DOM capture
│   │   ├── explorer/
│   │   │   ├── AIExplorer.java           # Main orchestrator
│   │   │   └── ExplorationResult.java
│   │   ├── flowmap/
│   │   │   └── FlowMapGenerator.java     # Diagram generation
│   │   ├── models/                       # Data models
│   │   │   ├── ScreenContext.java
│   │   │   ├── ScreenUnderstanding.java
│   │   │   ├── AccessibilityTree.java
│   │   │   ├── ExplorationAction.java
│   │   │   ├── FlowMap.java
│   │   │   └── UXFeedback.java
│   │   └── service/
│   │       ├── AIService.java            # Interface
│   │       └── impl/
│   │           └── MockAIService.java    # Rule-based AI
│   └── pageobjects/                      # Existing page objects
│
└── test/java/com/test/qa/
    └── test/
        ├── AIExploratoryTest.java        # TestNG tests
        └── examples/
            └── AIExplorerExample.java    # Standalone demo
```

---

## 🤝 Contributing

Ideas for enhancements:
- Add support for more AI providers (Gemini, LLaMA)
- Implement visual regression testing
- Add accessibility compliance checking
- Support for mobile app testing
- Parallel exploration strategies
- Machine learning for pattern recognition

---

## 📄 License

This project is provided as-is for educational and testing purposes.

---

## 🙏 Acknowledgments

- Selenium WebDriver for browser automation
- The accessibility testing community
- AI/ML research in software testing

---

## 📞 Support

For questions or issues:
1. Check the [examples](src/test/java/com/test/qa/test/examples/)
2. Review generated reports
3. Enable debug logging in `log4j.properties`

---

**Built with ❤️ for smarter testing**
