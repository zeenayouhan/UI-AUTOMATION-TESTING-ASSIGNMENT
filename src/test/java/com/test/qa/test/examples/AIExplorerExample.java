package com.test.qa.test.examples;

import com.test.qa.ai.analyzer.ScreenAnalyzer;
import com.test.qa.ai.explorer.AIExplorer;
import com.test.qa.ai.explorer.ExplorationResult;
import com.test.qa.ai.flowmap.FlowMapGenerator;
import com.test.qa.ai.models.*;
import com.test.qa.ai.service.AIService;
import com.test.qa.ai.service.impl.MockAIService;
import org.apache.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import java.util.HashSet;

/**
 * Standalone example showing how to use the AI Explorer
 * This can run independently without TestNG
 */
public class AIExplorerExample {
    private static final Logger LOGGER = Logger.getLogger(AIExplorerExample.class);
    
    public static void main(String[] args) {
        WebDriver driver = null;
        
        try {
            LOGGER.info("╔════════════════════════════════════════════════════════════════╗");
            LOGGER.info("║        AI EXPLORATORY TESTER - STANDALONE EXAMPLE             ║");
            LOGGER.info("╚════════════════════════════════════════════════════════════════╝\n");
            
            // 1. Setup WebDriver
            System.setProperty("webdriver.chrome.driver", "src/test/resources/drivers/chromedriver");
            driver = new ChromeDriver();
            driver.manage().window().maximize();
            
            // 2. Navigate to target website
            String targetUrl = "http://the-internet.herokuapp.com/";
            LOGGER.info("Navigating to: " + targetUrl);
            driver.get(targetUrl);
            
            // 3. Initialize AI Service (Mock or Real)
            AIService aiService = new MockAIService();
            // For real AI: AIService aiService = new OpenAIService("your-api-key");
            
            // 4. Create AI Explorer
            AIExplorer explorer = new AIExplorer(driver, aiService);
            
            // 5. Configure exploration parameters
            explorer.setMaxActions(20);  // How many actions to take
            explorer.setScreenshotDirectory("target/exploration-demo/");
            
            // 6. Set your exploration goal
            String goal = "Explore the website, identify all interactive elements, " +
                         "test navigation flows, and report any UX issues";
            
            LOGGER.info("Goal: " + goal + "\n");
            
            // 7. Start exploration!
            LOGGER.info("🚀 Starting AI-powered exploration...\n");
            ExplorationResult result = explorer.explore(goal);
            
            // 8. Generate reports
            LOGGER.info("\n📊 Generating reports...");
            FlowMapGenerator generator = new FlowMapGenerator();
            generator.exportAll(
                result.getFlowMap(),
                result.getUxFeedback(),
                "target/exploration-demo/reports/"
            );
            
            // 9. Display results
            LOGGER.info("\n" + result.getSummary());
            
            // 10. Access specific results programmatically
            FlowMap flowMap = result.getFlowMap();
            LOGGER.info("\n🔍 Key Findings:");
            LOGGER.info("   • Screens discovered: " + flowMap.getTotalNodes());
            LOGGER.info("   • Navigation paths: " + flowMap.getTotalEdges());
            LOGGER.info("   • Broken paths: " + flowMap.getBrokenPaths().size());
            LOGGER.info("   • UX issues found: " + result.getUxFeedback().size());
            
            // Show broken paths details
            if (!flowMap.getBrokenPaths().isEmpty()) {
                LOGGER.info("\n⚠️  Broken Paths Detected:");
                for (String nodeId : flowMap.getBrokenPaths()) {
                    FlowNode node = flowMap.getNode(nodeId);
                    LOGGER.info("   • " + node.getUrl() + " - " + node.getBrokenReason());
                }
            }
            
            // Show critical UX feedback
            LOGGER.info("\n💡 Critical UX Feedback:");
            result.getUxFeedback().stream()
                .filter(f -> f.getSeverityLevel() >= 7)
                .forEach(f -> LOGGER.info("   • " + f.getMessage()));
            
            LOGGER.info("\n✅ Exploration completed successfully!");
            LOGGER.info("📁 Reports saved to: target/exploration-demo/reports/");
            LOGGER.info("   - report.html (Open this in your browser!)");
            LOGGER.info("   - flowmap.json");
            LOGGER.info("   - flowmap.mmd (Mermaid diagram)");
            LOGGER.info("   - flowmap.dot (Graphviz)");
            
        } catch (Exception e) {
            LOGGER.error("Error during exploration", e);
            e.printStackTrace();
        } finally {
            if (driver != null) {
                driver.quit();
                LOGGER.info("\n👋 Browser closed. Goodbye!");
            }
        }
    }
    
    /**
     * Example: Using Screen Analyzer independently
     */
    public static void exampleScreenAnalyzer(WebDriver driver) {
        LOGGER.info("\n=== Screen Analyzer Example ===\n");
        
        ScreenAnalyzer analyzer = new ScreenAnalyzer(driver);
        
        // Capture current screen state
        ScreenContext context = analyzer.captureScreenContext();
        
        LOGGER.info("📱 Current Screen:");
        LOGGER.info("   URL: " + context.getPageUrl());
        LOGGER.info("   Title: " + context.getPageTitle());
        
        AccessibilityTree tree = context.getAccessibilityTree();
        LOGGER.info("   Total elements: " + tree.getNodes().size());
        LOGGER.info("   Interactive elements: " + tree.getTotalInteractiveElements());
        
        // Show interactive elements
        LOGGER.info("\n🎯 Interactive Elements:");
        for (AccessibilityNode node : tree.getInteractiveElements()) {
            LOGGER.info("   • " + node.getRole() + ": " + node.getName() + 
                       " [" + node.getLocator() + "]");
        }
    }
    
    /**
     * Example: Using AI Service directly
     */
    public static void exampleAIService(WebDriver driver) {
        LOGGER.info("\n=== AI Service Example ===\n");
        
        ScreenAnalyzer analyzer = new ScreenAnalyzer(driver);
        AIService aiService = new MockAIService();
        
        // Analyze current screen
        ScreenContext context = analyzer.captureScreenContext();
        ScreenUnderstanding understanding = aiService.analyzeScreen(context);
        
        LOGGER.info("🤖 AI Analysis:");
        LOGGER.info("   Purpose: " + understanding.getScreenPurpose());
        LOGGER.info("   Goal: " + understanding.getPrimaryGoal());
        LOGGER.info("   User Experience: " + understanding.getUserExperience());
        
        LOGGER.info("\n🎯 Call-to-Actions Found:");
        for (ActionableElement cta : understanding.getCtaElements()) {
            LOGGER.info("   • " + cta);
        }
        
        // Get next action recommendation
        ExplorationAction nextAction = aiService.decideNextAction(
            context, 
            understanding, 
            "Explore the application",
            new HashSet<>()
        );
        
        LOGGER.info("\n💡 AI Recommendation:");
        LOGGER.info("   " + nextAction);
    }
}
