# AI Exploratory Testing Framework - Architecture

## System Architecture

```
┌─────────────────────────────────────────────────────────────────────┐
│                                                                         │
│                         USER / TEST EXECUTION                          │
│                                                                         │
└───────────────────────────────┬─────────────────────────────────────┘
                                │
                                ▼
┌─────────────────────────────────────────────────────────────────────┐
│                         AI EXPLORER                                    │
│  ┌──────────────────────────────────────────────────────────────┐  │
│  │  • Orchestrates exploration loop                              │  │
│  │  • Manages state and history                                  │  │
│  │  • Executes actions on browser                                │  │
│  │  • Builds flow map                                            │  │
│  │  • Collects UX feedback                                       │  │
│  └──────────────────────────────────────────────────────────────┘  │
└───┬─────────────────┬─────────────────┬──────────────────┬─────────┘
    │                 │                 │                  │
    │                 │                 │                  │
    ▼                 ▼                 ▼                  ▼
┌─────────┐  ┌─────────────┐  ┌─────────────┐  ┌────────────────┐
│ Screen  │  │ AI Service  │  │  Flow Map   │  │  Selenium      │
│ Analyzer│  │ (Interface) │  │  Generator  │  │  WebDriver     │
└─────────┘  └─────────────┘  └─────────────┘  └────────────────┘
     │              │                 │
     │              │                 │
     ▼              ▼                 ▼
┌─────────┐  ┌─────────────┐  ┌─────────────┐
│ Capture │  │ Implement   │  │  Export     │
│ • Screenshot│ • MockAI   │  │  • JSON     │
│ • DOM Tree │ • OpenAI    │  │  • Mermaid  │
│ • A11y Tree│ • Claude    │  │  • Graphviz │
│          │  │ • Gemini    │  │  • HTML     │
└─────────┘  └─────────────┘  └─────────────┘
```

## Data Flow

```
┌──────────────────────────────────────────────────────────────────┐
│                    EXPLORATION LOOP                              │
└──────────────────────────────────────────────────────────────────┘

1. CAPTURE
   ┌────────────────┐
   │ Current Screen │
   │ • Screenshot   │──┐
   │ • DOM          │  │
   │ • A11y Tree    │  │
   └────────────────┘  │
                       │
                       ▼
2. ANALYZE          ┌──────────────────┐
   ┌────────────┐   │ ScreenContext   │
   │ AI Service │◄──┤ • Image (base64)│
   │ • Semantic │   │ • Elements      │
   │ • Visual   │   │ • Metadata      │
   │ • Context  │   └──────────────────┘
   └────────────┘
        │
        │ produces
        ▼
   ┌──────────────────────┐
   │ ScreenUnderstanding  │
   │ • Purpose            │
   │ • CTAs               │
   │ • User experience    │
   │ • Navigation options │
   └──────────────────────┘
        │
        │ + Exploration Goal
        │ + History
        ▼
3. DECIDE           ┌──────────────────┐
   ┌────────────┐   │ ExplorationAction│
   │ AI Service │──►│ • Type (Click)   │
   │ • Strategy │   │ • Target         │
   │ • Priority │   │ • Reasoning      │
   └────────────┘   └──────────────────┘
                             │
                             │
                             ▼
4. EXECUTE          ┌────────────────┐
   ┌────────────┐   │ Selenium       │
   │ WebDriver  │◄──┤ • Click        │
   │ • Actions  │   │ • Type         │
   │ • Wait     │   │ • Navigate     │
   └────────────┘   └────────────────┘
        │
        │
        ▼
5. RECORD           ┌─────────────┐
   ┌────────────┐   │ FlowMap     │
   │ Flow Node  │──►│ • Nodes     │
   │ Flow Edge  │   │ • Edges     │
   │ UX Feedback│   │ • Metadata  │
   └────────────┘   └─────────────┘
        │
        │ Loop back to step 1
        ▼
   [Continue or Stop?]
        │
        │ Stop conditions:
        │ • Goal reached
        │ • Max actions
        │ • Stuck state
        │ • Error state
        ▼
6. REPORT           ┌─────────────────┐
   ┌────────────┐   │ Generated       │
   │ Flow Map   │──►│ • HTML Report   │
   │ Generator  │   │ • Flow Diagram  │
   │            │   │ • UX Insights   │
   └────────────┘   └─────────────────┘
```

## Component Details

### 1. Screen Analyzer
**Purpose**: Capture comprehensive screen state

**Inputs**:
- WebDriver instance
- Current page

**Outputs**:
- Screenshot (base64)
- Accessibility tree
- Page metadata (URL, title)

**Key Methods**:
```java
ScreenContext captureScreenContext()
AccessibilityTree buildAccessibilityTree()
String captureScreenshotAsBase64()
```

### 2. AI Service
**Purpose**: Understand screens and make decisions

**Interface**:
```java
ScreenUnderstanding analyzeScreen(ScreenContext)
ExplorationAction decideNextAction(...)
UXFeedback generateUXFeedback(...)
boolean isStuckOrErrorState(...)
String generateExplorationSummary(...)
```

**Implementations**:
- `MockAIService`: Rule-based logic (no API)
- `OpenAIService`: GPT-4 Vision API
- `ClaudeService`: Anthropic API
- `GeminiService`: Google API

### 3. AI Explorer
**Purpose**: Orchestrate exploration

**Responsibilities**:
- Loop through exploration steps
- Execute actions via WebDriver
- Build flow map
- Collect feedback
- Detect terminal states

**Configuration**:
```java
setMaxActions(int)
setExplorationGoal(String)
setScreenshotDirectory(String)
```

### 4. Flow Map Generator
**Purpose**: Visualize exploration results

**Exports**:
- JSON (machine-readable)
- Mermaid (markdown diagrams)
- DOT (Graphviz)
- HTML (interactive report)

### 5. Data Models

#### ScreenContext
Current page state: screenshot, DOM, metadata

#### ScreenUnderstanding
AI's interpretation: purpose, CTAs, UX assessment

#### ExplorationAction
Next step: action type, target, reasoning

#### FlowMap
Graph structure: nodes (screens), edges (transitions)

#### UXFeedback
Human insights: issue type, severity, suggestions

## Exploration Algorithm

```
PROCEDURE explore(goal):
    visitedScreens = {}
    flowMap = new FlowMap()
    feedbackList = []
    actionCount = 0
    
    WHILE actionCount < maxActions:
        // 1. Capture
        context = screenAnalyzer.capture()
        screenId = generateId(context)
        
        // 2. Analyze
        understanding = aiService.analyze(context)
        
        // 3. Record
        node = createOrUpdateNode(screenId, understanding)
        flowMap.add(node)
        
        feedback = aiService.generateFeedback(context, understanding, node)
        IF feedback THEN feedbackList.add(feedback)
        
        // 4. Check termination
        IF aiService.isStuck(context, understanding) THEN
            BREAK
        END IF
        
        // 5. Decide
        action = aiService.decideNext(context, understanding, goal, visitedScreens)
        
        IF action.type == COMPLETE OR action.type == STUCK THEN
            BREAK
        END IF
        
        // 6. Execute
        success = executeAction(action)
        IF NOT success THEN
            node.markBroken("Action failed")
            BREAK
        END IF
        
        // 7. Update state
        visitedScreens.add(screenId)
        actionCount++
        
        wait(1000) // Stabilize
    END WHILE
    
    // 8. Generate reports
    summary = aiService.generateSummary(flowMap, feedbackList)
    generator.exportAll(flowMap, feedbackList, outputDir)
    
    RETURN new ExplorationResult(flowMap, feedbackList, summary)
END PROCEDURE
```

## AI Decision Logic (MockAI)

```
FUNCTION decideNextAction(context, understanding, goal, visited):
    
    // Priority 1: Handle error/stuck states
    IF understanding.isErrorState THEN
        RETURN action(STUCK, null, "Error detected")
    END IF
    
    IF understanding.isDeadEnd THEN
        RETURN action(NAVIGATE_BACK, null, "Dead end")
    END IF
    
    // Priority 2: Click primary CTA
    FOR EACH cta IN understanding.ctaElements:
        IF cta.isPrimary THEN
            RETURN action(CLICK, cta.locator, "Primary CTA")
        END IF
    END FOR
    
    // Priority 3: Fill forms
    FOR EACH cta IN understanding.ctaElements:
        IF cta.isInput AND cta.hasSuggestedValue THEN
            RETURN action(TYPE, cta.locator, "Fill form")
        END IF
    END FOR
    
    // Priority 4: Explore links (by importance)
    sortedCTAs = sort(understanding.ctaElements BY importance DESC)
    FOR EACH cta IN sortedCTAs:
        IF cta.type == "link" AND NOT visited(cta.target) THEN
            RETURN action(CLICK, cta.locator, "Explore link")
        END IF
    END FOR
    
    // Priority 5: Try buttons
    FOR EACH cta IN sortedCTAs:
        IF cta.type == "button" THEN
            RETURN action(CLICK, cta.locator, "Click button")
        END IF
    END FOR
    
    // No viable action
    RETURN action(STUCK, null, "No options")
END FUNCTION
```

## Extension Points

### Custom AI Provider
```java
public class MyAIService implements AIService {
    @Override
    public ScreenUnderstanding analyzeScreen(ScreenContext context) {
        // Your AI logic
        // Call your API
        // Parse response
    }
}
```

### Custom Action Executor
```java
public class CustomExplorer extends AIExplorer {
    @Override
    protected boolean executeAction(ExplorationAction action) {
        // Custom action execution
        // Add logging, screenshots, etc.
    }
}
```

### Custom Report Generator
```java
public class CustomReportGenerator extends FlowMapGenerator {
    public void exportToCustomFormat(FlowMap map, String path) {
        // Your custom format
    }
}
```

## Performance Considerations

- **Screenshot Capture**: ~200ms per screen
- **Accessibility Tree Build**: ~500ms per screen
- **AI Analysis (Mock)**: ~10ms per screen
- **AI Analysis (OpenAI)**: ~2-5s per screen
- **Action Execution**: ~1-3s per action

**Typical Exploration**:
- 20 actions ≈ 2-5 minutes (Mock AI)
- 20 actions ≈ 5-10 minutes (Real AI)

## Scalability

**Parallel Exploration** (experimental):
- Multiple explorers with different starting points
- Merge flow maps
- Requires coordination for shared state

**Cloud Deployment**:
- Selenium Grid for browser instances
- API rate limiting for AI providers
- Distributed screenshot storage

---

**See also**: 
- README.md - Full documentation
- QUICKSTART.md - Getting started guide
- Examples in `src/test/java/com/test/qa/test/examples/`
