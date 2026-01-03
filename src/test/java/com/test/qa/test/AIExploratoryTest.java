package com.test.qa.test;

import com.test.qa.ai.analyzer.ScreenAnalyzer;
import com.test.qa.ai.explorer.AIExplorer;
import com.test.qa.ai.explorer.ExplorationResult;
import com.test.qa.ai.flowmap.FlowMapGenerator;
import com.test.qa.ai.service.impl.MockAIService;
import com.test.qa.pageobjects.utils.PageBase;
import org.apache.log4j.Logger;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

/**
 * Example test demonstrating AI-powered exploratory testing
 */
public class AIExploratoryTest {
    private static final Logger LOGGER = Logger.getLogger(AIExploratoryTest.class);
    private AIExplorer aiExplorer;
    private FlowMapGenerator flowMapGenerator;
    
    @BeforeClass
    public void setup() {
        try {
            LOGGER.info("=== Starting AI Exploratory Testing Demo ===");
            
            // Initialize browser
            PageBase.initiateDriver();
            
            // Initialize AI explorer with mock AI service
            MockAIService aiService = new MockAIService();
            aiExplorer = new AIExplorer(PageBase.getDriver(), aiService);
            
            // Configure exploration
            aiExplorer.setMaxActions(15); // Limit to 15 actions for demo
            aiExplorer.setScreenshotDirectory("target/ai-exploration/");
            
            // Initialize flow map generator
            flowMapGenerator = new FlowMapGenerator();
            
            LOGGER.info("AI Explorer initialized successfully");
            
        } catch (Exception e) {
            LOGGER.error("Error in setup", e);
            throw new RuntimeException("Setup failed", e);
        }
    }
    
    @Test(priority = 1)
    public void testBasicExploration() {
        LOGGER.info("\n╔════════════════════════════════════════════════════════════════╗");
        LOGGER.info("║  TEST: Basic AI Exploration                                   ║");
        LOGGER.info("╚════════════════════════════════════════════════════════════════╝\n");
        
        // Set exploration goal
        String goal = "Explore the website and identify all main features and navigation paths";
        
        // Start exploration
        ExplorationResult result = aiExplorer.explore(goal);
        
        // Generate reports
        flowMapGenerator.exportAll(
            result.getFlowMap(), 
            result.getUxFeedback(), 
            "target/ai-exploration/reports/"
        );
        
        // Log summary
        LOGGER.info("\n" + result.getSummary());
        
        // Assertions
        assert result.getFlowMap().getTotalNodes() > 0 : "Should have discovered at least one screen";
        LOGGER.info("\n✅ Basic exploration test completed");
    }
    
    @Test(priority = 2)
    public void testLoginFlowExploration() {
        LOGGER.info("\n╔════════════════════════════════════════════════════════════════╗");
        LOGGER.info("║  TEST: Login Flow Exploration                                 ║");
        LOGGER.info("╚════════════════════════════════════════════════════════════════╝\n");
        
        // Navigate to login page
        PageBase.getDriver().get("http://the-internet.herokuapp.com/login");
        
        // Configure explorer for login flow
        aiExplorer.setMaxActions(10);
        aiExplorer.setExplorationGoal("Test the login functionality and explore outcomes");
        
        // Start exploration
        ExplorationResult result = aiExplorer.explore("Test login flow with various scenarios");
        
        // Generate reports
        flowMapGenerator.exportAll(
            result.getFlowMap(),
            result.getUxFeedback(),
            "target/ai-exploration/login-flow/"
        );
        
        LOGGER.info("\n" + result.getSummary());
        LOGGER.info("\n✅ Login flow exploration test completed");
    }
    
    @Test(priority = 3)
    public void testFormDiscovery() {
        LOGGER.info("\n╔════════════════════════════════════════════════════════════════╗");
        LOGGER.info("║  TEST: Form Discovery and Interaction                         ║");
        LOGGER.info("╚════════════════════════════════════════════════════════════════╝\n");
        
        // Navigate to a form page
        PageBase.getDriver().get("http://the-internet.herokuapp.com/");
        
        // New explorer instance for clean state
        MockAIService aiService = new MockAIService();
        AIExplorer formExplorer = new AIExplorer(PageBase.getDriver(), aiService);
        formExplorer.setMaxActions(20);
        formExplorer.setScreenshotDirectory("target/ai-exploration/forms/");
        
        // Explore forms
        ExplorationResult result = formExplorer.explore(
            "Discover and interact with forms, inputs, and interactive elements"
        );
        
        // Generate reports
        flowMapGenerator.exportAll(
            result.getFlowMap(),
            result.getUxFeedback(),
            "target/ai-exploration/form-discovery/"
        );
        
        LOGGER.info("\n" + result.getSummary());
        LOGGER.info("\n✅ Form discovery test completed");
    }
    
    @Test(priority = 4)
    public void testScreenAnalyzerDirectly() {
        LOGGER.info("\n╔════════════════════════════════════════════════════════════════╗");
        LOGGER.info("║  TEST: Direct Screen Analyzer Usage                           ║");
        LOGGER.info("╚════════════════════════════════════════════════════════════════╝\n");
        
        // Navigate to a page
        PageBase.getDriver().get("http://the-internet.herokuapp.com/");
        
        // Use screen analyzer directly
        ScreenAnalyzer analyzer = new ScreenAnalyzer(PageBase.getDriver());
        
        // Capture screen context
        var context = analyzer.captureScreenContext();
        
        LOGGER.info("Page URL: " + context.getPageUrl());
        LOGGER.info("Page Title: " + context.getPageTitle());
        LOGGER.info("Total nodes in accessibility tree: " + context.getAccessibilityTree().getNodes().size());
        LOGGER.info("Interactive elements: " + context.getAccessibilityTree().getTotalInteractiveElements());
        
        // Save screenshot
        String screenshotPath = "target/ai-exploration/direct-analysis/homepage.png";
        analyzer.saveScreenshot(screenshotPath);
        LOGGER.info("Screenshot saved to: " + screenshotPath);
        
        // Display accessibility tree (first 20 nodes)
        LOGGER.info("\nAccessibility Tree Sample:");
        int count = 0;
        for (var node : context.getAccessibilityTree().getNodes()) {
            if (count++ > 20) break;
            LOGGER.info(node.toString());
        }
        
        assert context.getAccessibilityTree().getNodes().size() > 0 : 
            "Accessibility tree should have nodes";
        LOGGER.info("\n✅ Direct screen analyzer test completed");
    }
    
    @AfterClass
    public void teardown() {
        LOGGER.info("\n=== AI Exploratory Testing Demo Completed ===");
        LOGGER.info("Reports available at: target/ai-exploration/");
        
        if (PageBase.getDriver() != null) {
            PageBase.closeDriver();
        }
    }
}
