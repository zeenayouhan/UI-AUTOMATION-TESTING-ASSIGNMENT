package com.test.qa.ai.explorer;

import com.test.qa.ai.analyzer.ScreenAnalyzer;
import com.test.qa.ai.models.*;
import com.test.qa.ai.service.AIService;
import org.apache.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.io.File;
import java.util.*;

/**
 * AI-powered exploratory tester that dynamically explores web applications
 */
public class AIExplorer {
    private static final Logger LOGGER = Logger.getLogger(AIExplorer.class);
    
    private WebDriver driver;
    private AIService aiService;
    private ScreenAnalyzer screenAnalyzer;
    private FlowMap flowMap;
    private List<UXFeedback> uxFeedbackList;
    private Set<String> visitedScreens;
    private String screenshotDirectory;
    private int maxActions;
    private int actionCount;
    private String explorationGoal;
    
    public AIExplorer(WebDriver driver, AIService aiService) {
        this.driver = driver;
        this.aiService = aiService;
        this.screenAnalyzer = new ScreenAnalyzer(driver);
        this.flowMap = new FlowMap();
        this.uxFeedbackList = new ArrayList<>();
        this.visitedScreens = new HashSet<>();
        this.screenshotDirectory = "target/exploration-screenshots/";
        this.maxActions = 50; // Default max actions
        this.actionCount = 0;
        this.explorationGoal = "Explore the application and understand its flows";
        
        // Create screenshot directory
        new File(screenshotDirectory).mkdirs();
    }
    
    /**
     * Start exploration from current page
     */
    public ExplorationResult explore() {
        return explore(explorationGoal);
    }
    
    /**
     * Start exploration with a specific goal
     */
    public ExplorationResult explore(String goal) {
        this.explorationGoal = goal;
        LOGGER.info("Starting AI exploration with goal: " + goal);
        
        try {
            boolean shouldContinue = true;
            FlowNode previousNode = null;
            
            while (shouldContinue && actionCount < maxActions) {
                actionCount++;
                LOGGER.info("=== Exploration Step " + actionCount + " ===");
                
                // Capture current screen state
                ScreenContext context = screenAnalyzer.captureScreenContext();
                String screenId = generateScreenId(context);
                
                // Save screenshot
                String screenshotPath = screenshotDirectory + "screen_" + actionCount + ".png";
                screenAnalyzer.saveScreenshot(screenshotPath);
                
                // Analyze screen with AI
                ScreenUnderstanding understanding = aiService.analyzeScreen(context);
                LOGGER.info("Screen Purpose: " + understanding.getScreenPurpose());
                LOGGER.info("Primary Goal: " + understanding.getPrimaryGoal());
                
                // Create or update flow node
                FlowNode currentNode = createOrUpdateFlowNode(screenId, context, understanding, screenshotPath);
                
                // Create edge from previous node if exists
                if (previousNode != null) {
                    FlowEdge edge = new FlowEdge(previousNode.getId(), currentNode.getId(), "navigation");
                    flowMap.addEdge(edge);
                }
                
                // Generate UX feedback
                UXFeedback feedback = aiService.generateUXFeedback(context, understanding, currentNode);
                if (feedback != null) {
                    uxFeedbackList.add(feedback);
                    LOGGER.info("UX Feedback: " + feedback.getMessage());
                }
                
                // Check if stuck or error state
                if (aiService.isStuckOrErrorState(context, understanding)) {
                    LOGGER.warn("Stuck or error state detected. Stopping exploration.");
                    currentNode.setBrokenPath(true);
                    currentNode.setBrokenReason("Stuck or error state");
                    break;
                }
                
                // Decide next action
                ExplorationAction action = aiService.decideNextAction(
                    context, understanding, explorationGoal, visitedScreens
                );
                
                LOGGER.info("Next Action: " + action);
                
                // Execute action
                if (action.getActionType() == ExplorationAction.ActionType.COMPLETE) {
                    LOGGER.info("Goal reached! Exploration complete.");
                    break;
                }
                
                if (action.getActionType() == ExplorationAction.ActionType.STUCK) {
                    LOGGER.warn("AI cannot decide next action. Stopping.");
                    currentNode.setBrokenPath(true);
                    currentNode.setBrokenReason("No viable next action");
                    break;
                }
                
                boolean actionSuccess = executeAction(action);
                if (!actionSuccess) {
                    LOGGER.warn("Action execution failed: " + action);
                    currentNode.setBrokenPath(true);
                    currentNode.setBrokenReason("Action execution failed: " + action.getActionType());
                    break;
                }
                
                // Mark screen as visited
                visitedScreens.add(screenId);
                previousNode = currentNode;
                
                // Small wait for page to stabilize
                Thread.sleep(1000);
            }
            
            if (actionCount >= maxActions) {
                LOGGER.warn("Max actions reached. Stopping exploration.");
            }
            
            flowMap.setExplorationEndTime(System.currentTimeMillis());
            
            // Generate summary
            String summary = aiService.generateExplorationSummary(flowMap, uxFeedbackList);
            LOGGER.info("\n" + summary);
            
            return new ExplorationResult(flowMap, uxFeedbackList, summary);
            
        } catch (Exception e) {
            LOGGER.error("Error during exploration", e);
            throw new RuntimeException("Exploration failed", e);
        }
    }
    
    /**
     * Generate unique screen ID based on URL and key content
     */
    private String generateScreenId(ScreenContext context) {
        String url = context.getPageUrl();
        String title = context.getPageTitle();
        return "screen_" + Math.abs((url + title).hashCode());
    }
    
    /**
     * Create or update flow node
     */
    private FlowNode createOrUpdateFlowNode(String screenId, ScreenContext context, 
                                           ScreenUnderstanding understanding, String screenshotPath) {
        FlowNode node = flowMap.getNode(screenId);
        
        if (node == null) {
            node = new FlowNode(screenId, understanding.getScreenPurpose(), context.getPageUrl());
            node.setScreenshotPath(screenshotPath);
            
            // Set entry point if first screen
            if (flowMap.getTotalNodes() == 0) {
                node.setEntryPoint(true);
                flowMap.setStartNodeId(screenId);
            }
            
            flowMap.addNode(node);
        }
        
        node.incrementVisitCount();
        node.addMetadata("lastVisit", String.valueOf(System.currentTimeMillis()));
        node.addMetadata("title", context.getPageTitle());
        
        return node;
    }
    
    /**
     * Execute the exploration action
     */
    private boolean executeAction(ExplorationAction action) {
        try {
            switch (action.getActionType()) {
                case CLICK:
                    return performClick(action.getTargetLocator());
                    
                case TYPE:
                    return performType(action.getTargetLocator(), action.getInputValue());
                    
                case SELECT:
                    return performSelect(action.getTargetLocator(), action.getInputValue());
                    
                case NAVIGATE_BACK:
                    driver.navigate().back();
                    return true;
                    
                case SCROLL:
                    return performScroll();
                    
                case WAIT:
                    Thread.sleep(2000);
                    return true;
                    
                default:
                    LOGGER.warn("Unknown action type: " + action.getActionType());
                    return false;
            }
        } catch (Exception e) {
            LOGGER.error("Error executing action: " + action, e);
            return false;
        }
    }
    
    /**
     * Perform click action
     */
    private boolean performClick(String locator) {
        try {
            WebElement element = findElement(locator);
            if (element != null && element.isDisplayed() && element.isEnabled()) {
                element.click();
                LOGGER.info("Clicked element: " + locator);
                return true;
            }
        } catch (Exception e) {
            LOGGER.error("Error clicking element: " + locator, e);
        }
        return false;
    }
    
    /**
     * Perform type action
     */
    private boolean performType(String locator, String value) {
        try {
            WebElement element = findElement(locator);
            if (element != null && element.isDisplayed() && element.isEnabled()) {
                element.clear();
                element.sendKeys(value);
                LOGGER.info("Typed '" + value + "' into element: " + locator);
                return true;
            }
        } catch (Exception e) {
            LOGGER.error("Error typing into element: " + locator, e);
        }
        return false;
    }
    
    /**
     * Perform select action
     */
    private boolean performSelect(String locator, String value) {
        try {
            WebElement element = findElement(locator);
            if (element != null && element.isDisplayed() && element.isEnabled()) {
                element.sendKeys(value);
                LOGGER.info("Selected '" + value + "' in element: " + locator);
                return true;
            }
        } catch (Exception e) {
            LOGGER.error("Error selecting in element: " + locator, e);
        }
        return false;
    }
    
    /**
     * Perform scroll action
     */
    private boolean performScroll() {
        try {
            ((org.openqa.selenium.JavascriptExecutor) driver)
                .executeScript("window.scrollBy(0, 500)");
            return true;
        } catch (Exception e) {
            LOGGER.error("Error scrolling", e);
            return false;
        }
    }
    
    /**
     * Find element by locator string
     */
    private WebElement findElement(String locator) {
        try {
            if (locator.startsWith("id=")) {
                return driver.findElement(By.id(locator.substring(3)));
            } else if (locator.startsWith("name=")) {
                return driver.findElement(By.name(locator.substring(5)));
            } else if (locator.startsWith("class=")) {
                return driver.findElement(By.className(locator.substring(6)));
            } else if (locator.contains("[text='")) {
                String text = locator.substring(locator.indexOf("'") + 1, locator.lastIndexOf("'"));
                return driver.findElement(By.linkText(text));
            }
            // Fallback: try CSS selector
            return driver.findElement(By.cssSelector(locator));
        } catch (Exception e) {
            LOGGER.warn("Could not find element: " + locator);
            return null;
        }
    }
    
    // Getters and Setters
    public void setMaxActions(int maxActions) {
        this.maxActions = maxActions;
    }
    
    public void setExplorationGoal(String goal) {
        this.explorationGoal = goal;
    }
    
    public void setScreenshotDirectory(String directory) {
        this.screenshotDirectory = directory;
        new File(directory).mkdirs();
    }
    
    public FlowMap getFlowMap() {
        return flowMap;
    }
    
    public List<UXFeedback> getUxFeedbackList() {
        return uxFeedbackList;
    }
}
