package com.test.qa.ai.service.impl;

import com.test.qa.ai.models.*;
import com.test.qa.ai.service.AIService;
import org.apache.log4j.Logger;

import java.util.*;

/**
 * Mock AI service implementation using rule-based logic
 * In production, this would call OpenAI, Claude, or Gemini APIs
 */
public class MockAIService implements AIService {
    private static final Logger LOGGER = Logger.getLogger(MockAIService.class);
    private Random random = new Random();
    
    @Override
    public ScreenUnderstanding analyzeScreen(ScreenContext context) {
        ScreenUnderstanding understanding = new ScreenUnderstanding();
        
        String url = context.getPageUrl().toLowerCase();
        String title = context.getPageTitle().toLowerCase();
        AccessibilityTree tree = context.getAccessibilityTree();
        
        // Determine screen purpose based on URL and content
        understanding.setScreenPurpose(inferScreenPurpose(url, title, tree));
        understanding.setPrimaryGoal(inferPrimaryGoal(understanding.getScreenPurpose()));
        
        // Identify CTAs
        List<ActionableElement> ctas = identifyCTAs(tree);
        understanding.setCtaElements(ctas);
        
        // Identify navigation options
        List<String> navOptions = identifyNavigationOptions(tree);
        understanding.setNavigationOptions(navOptions);
        
        // Check for error state
        understanding.setErrorState(detectErrorState(url, title, tree));
        
        // Determine if dead end
        understanding.setDeadEnd(ctas.isEmpty() && navOptions.isEmpty());
        
        // User experience assessment
        understanding.setUserExperience(assessUserExperience(understanding));
        
        understanding.setConfidenceScore(0.75);
        understanding.setReasoning("Screen analysis based on URL patterns, page title, and accessibility tree");
        
        return understanding;
    }
    
    @Override
    public ExplorationAction decideNextAction(ScreenContext context, 
                                             ScreenUnderstanding understanding, 
                                             String goal,
                                             Set<String> visitedScreens) {
        
        // If error state, stop
        if (understanding.isErrorState()) {
            return new ExplorationAction(ExplorationAction.ActionType.STUCK, null, 
                "Error state detected");
        }
        
        // If dead end, go back or stop
        if (understanding.isDeadEnd()) {
            return new ExplorationAction(ExplorationAction.ActionType.NAVIGATE_BACK, null,
                "Dead end - navigating back");
        }
        
        // Priority 1: Click primary CTA if available
        for (ActionableElement cta : understanding.getCtaElements()) {
            if (cta.isPrimaryCTA() && !cta.getLocator().isEmpty()) {
                return new ExplorationAction(ExplorationAction.ActionType.CLICK, 
                    cta.getLocator(), "Clicking primary CTA: " + cta.getLabel());
            }
        }
        
        // Priority 2: Fill in forms if present
        for (ActionableElement cta : understanding.getCtaElements()) {
            if (cta.getElementType().contains("input") && cta.getSuggestedValue() != null) {
                ExplorationAction action = new ExplorationAction(ExplorationAction.ActionType.TYPE,
                    cta.getLocator(), "Filling form field: " + cta.getLabel());
                action.setInputValue(cta.getSuggestedValue());
                return action;
            }
        }
        
        // Priority 3: Click any unvisited link
        List<ActionableElement> sortedCtas = new ArrayList<>(understanding.getCtaElements());
        sortedCtas.sort((a, b) -> Integer.compare(b.getImportance(), a.getImportance()));
        
        for (ActionableElement cta : sortedCtas) {
            if (cta.getElementType().equals("link") && !cta.getLocator().isEmpty()) {
                return new ExplorationAction(ExplorationAction.ActionType.CLICK,
                    cta.getLocator(), "Exploring link: " + cta.getLabel());
            }
        }
        
        // Priority 4: Click buttons
        for (ActionableElement cta : sortedCtas) {
            if (cta.getElementType().equals("button") && !cta.getLocator().isEmpty()) {
                return new ExplorationAction(ExplorationAction.ActionType.CLICK,
                    cta.getLocator(), "Clicking button: " + cta.getLabel());
            }
        }
        
        // No viable action
        return new ExplorationAction(ExplorationAction.ActionType.STUCK, null,
            "No viable next action found");
    }
    
    @Override
    public UXFeedback generateUXFeedback(ScreenContext context, 
                                        ScreenUnderstanding understanding,
                                        FlowNode flowNode) {
        
        // Generate feedback based on understanding
        if (understanding.isErrorState()) {
            UXFeedback feedback = new UXFeedback(
                flowNode.getId(), 
                context.getPageUrl(),
                UXFeedback.FeedbackType.BROKEN_FLOW,
                "User encounters an error state - broken flow detected"
            );
            feedback.setSeverityLevel(9);
            feedback.setContext(understanding.getScreenPurpose());
            feedback.addSuggestedImprovement("Add proper error handling and recovery options");
            feedback.addSuggestedImprovement("Provide clear error messages and next steps");
            return feedback;
        }
        
        if (understanding.isDeadEnd()) {
            UXFeedback feedback = new UXFeedback(
                flowNode.getId(),
                context.getPageUrl(),
                UXFeedback.FeedbackType.BROKEN_FLOW,
                "User feels stuck here - no clear path forward"
            );
            feedback.setSeverityLevel(8);
            feedback.setContext("Dead end screen with no navigation options");
            feedback.addSuggestedImprovement("Add navigation links or back button");
            return feedback;
        }
        
        // Check for unclear CTAs
        if (understanding.getCtaElements().size() > 0) {
            long unclearCtas = understanding.getCtaElements().stream()
                .filter(cta -> cta.getLabel().contains("(no label)") || cta.getImportance() < 3)
                .count();
            
            if (unclearCtas > understanding.getCtaElements().size() / 2) {
                UXFeedback feedback = new UXFeedback(
                    flowNode.getId(),
                    context.getPageUrl(),
                    UXFeedback.FeedbackType.UNCLEAR_CTA,
                    "CTAs are unclear or poorly labeled - user may be confused about next action"
                );
                feedback.setSeverityLevel(6);
                feedback.setContext(understanding.getCtaElements().size() + " CTAs, many unlabeled");
                feedback.addSuggestedImprovement("Add clear, descriptive labels to all interactive elements");
                return feedback;
            }
        }
        
        // Check for too many steps (visited same screen multiple times)
        if (flowNode.getVisitCount() > 2) {
            UXFeedback feedback = new UXFeedback(
                flowNode.getId(),
                context.getPageUrl(),
                UXFeedback.FeedbackType.TOO_MANY_STEPS,
                "User is revisiting this screen repeatedly - possible navigation loop or confusion"
            );
            feedback.setSeverityLevel(7);
            feedback.setContext("Screen visited " + flowNode.getVisitCount() + " times");
            feedback.addSuggestedImprovement("Simplify navigation flow to reduce back-and-forth");
            return feedback;
        }
        
        // Positive feedback for clear screens
        if (understanding.getCtaElements().size() > 0 && 
            !understanding.getScreenPurpose().equals("unknown")) {
            UXFeedback feedback = new UXFeedback(
                flowNode.getId(),
                context.getPageUrl(),
                UXFeedback.FeedbackType.POSITIVE,
                "Good flow - clear purpose and actionable elements"
            );
            feedback.setSeverityLevel(2);
            feedback.setContext(understanding.getScreenPurpose() + " screen with clear CTAs");
            return feedback;
        }
        
        return null;
    }
    
    @Override
    public boolean isStuckOrErrorState(ScreenContext context, ScreenUnderstanding understanding) {
        return understanding.isErrorState() || 
               (understanding.isDeadEnd() && understanding.getNavigationOptions().isEmpty());
    }
    
    @Override
    public String generateExplorationSummary(FlowMap flowMap, List<UXFeedback> feedbackList) {
        StringBuilder summary = new StringBuilder();
        summary.append("\n╔════════════════════════════════════════════════════════════════╗\n");
        summary.append("║           AI EXPLORATORY TESTING SUMMARY                      ║\n");
        summary.append("╚════════════════════════════════════════════════════════════════╝\n\n");
        
        // Exploration stats
        long durationMs = flowMap.getExplorationEndTime() - flowMap.getExplorationStartTime();
        summary.append("📊 EXPLORATION STATISTICS:\n");
        summary.append("   • Total screens discovered: ").append(flowMap.getTotalNodes()).append("\n");
        summary.append("   • Total transitions: ").append(flowMap.getTotalEdges()).append("\n");
        summary.append("   • Entry points: ").append(flowMap.getEntryPoints().size()).append("\n");
        summary.append("   • Exit points: ").append(flowMap.getExitPoints().size()).append("\n");
        summary.append("   • Broken paths: ").append(flowMap.getBrokenPaths().size()).append("\n");
        summary.append("   • Duration: ").append(durationMs / 1000).append(" seconds\n\n");
        
        // Screen breakdown
        summary.append("🗺️  SCREEN MAP:\n");
        for (FlowNode node : flowMap.getNodes().values()) {
            summary.append("   [").append(node.getScreenPurpose()).append("] ");
            summary.append(node.getUrl()).append("\n");
            if (node.isBrokenPath()) {
                summary.append("      ⚠️  BROKEN: ").append(node.getBrokenReason()).append("\n");
            }
            if (node.getVisitCount() > 1) {
                summary.append("      🔄 Visited ").append(node.getVisitCount()).append(" times\n");
            }
        }
        summary.append("\n");
        
        // UX Feedback summary
        summary.append("💡 UX FEEDBACK SUMMARY:\n");
        Map<UXFeedback.FeedbackType, Integer> feedbackCounts = new HashMap<>();
        for (UXFeedback feedback : feedbackList) {
            feedbackCounts.merge(feedback.getFeedbackType(), 1, Integer::sum);
        }
        
        for (Map.Entry<UXFeedback.FeedbackType, Integer> entry : feedbackCounts.entrySet()) {
            summary.append("   • ").append(entry.getKey()).append(": ")
                   .append(entry.getValue()).append(" issue(s)\n");
        }
        summary.append("\n");
        
        // Detailed feedback
        summary.append("🔍 DETAILED FEEDBACK:\n");
        List<UXFeedback> sortedFeedback = new ArrayList<>(feedbackList);
        sortedFeedback.sort((a, b) -> Integer.compare(b.getSeverityLevel(), a.getSeverityLevel()));
        
        int count = 0;
        for (UXFeedback feedback : sortedFeedback) {
            if (count++ >= 10) break; // Show top 10
            summary.append("\n   ").append(feedback.getFeedbackType())
                   .append(" (Severity: ").append(feedback.getSeverityLevel()).append("/10)\n");
            summary.append("   └─ ").append(feedback.getMessage()).append("\n");
            summary.append("      URL: ").append(feedback.getScreenUrl()).append("\n");
            if (!feedback.getSuggestedImprovements().isEmpty()) {
                summary.append("      Suggestions:\n");
                for (String improvement : feedback.getSuggestedImprovements()) {
                    summary.append("         • ").append(improvement).append("\n");
                }
            }
        }
        
        summary.append("\n");
        summary.append("═══════════════════════════════════════════════════════════════\n");
        summary.append("End of Exploration Report\n");
        summary.append("═══════════════════════════════════════════════════════════════\n");
        
        return summary.toString();
    }
    
    // Helper methods
    
    private String inferScreenPurpose(String url, String title, AccessibilityTree tree) {
        if (url.contains("login") || title.contains("login") || title.contains("sign in")) {
            return "login";
        }
        if (url.contains("register") || url.contains("signup") || title.contains("sign up")) {
            return "registration";
        }
        if (url.contains("error") || title.contains("error") || title.contains("404")) {
            return "error";
        }
        if (url.contains("search") || title.contains("search")) {
            return "search";
        }
        if (url.contains("list") || url.contains("browse") || title.contains("list")) {
            return "list";
        }
        if (url.contains("detail") || url.contains("view")) {
            return "detail";
        }
        if (tree.getInteractiveElements().stream()
            .anyMatch(n -> n.getRole().contains("input"))) {
            return "form";
        }
        return "content";
    }
    
    private String inferPrimaryGoal(String screenPurpose) {
        switch (screenPurpose) {
            case "login":
                return "Authenticate user credentials";
            case "registration":
                return "Create new user account";
            case "form":
                return "Collect user information";
            case "list":
                return "Browse and select items";
            case "detail":
                return "View item details";
            case "search":
                return "Find specific content";
            case "error":
                return "Inform user of error and provide recovery";
            default:
                return "Present information and navigation options";
        }
    }
    
    private List<ActionableElement> identifyCTAs(AccessibilityTree tree) {
        List<ActionableElement> ctas = new ArrayList<>();
        
        for (AccessibilityNode node : tree.getInteractiveElements()) {
            String role = node.getRole().toLowerCase();
            String name = node.getName().toLowerCase();
            
            int importance = calculateImportance(role, name);
            
            ActionableElement element = new ActionableElement(
                role,
                node.getName(),
                node.getLocator(),
                importance
            );
            
            // Determine action type
            if (role.contains("input")) {
                element.setExpectedAction("type");
                element.setSuggestedValue(generateSampleValue(name));
            } else if (role.equals("button") || role.equals("link")) {
                element.setExpectedAction("click");
            }
            
            // Mark primary CTAs
            if (name.contains("submit") || name.contains("login") || 
                name.contains("sign in") || name.contains("continue") ||
                name.contains("next")) {
                element.setPrimaryCTA(true);
            }
            
            ctas.add(element);
        }
        
        return ctas;
    }
    
    private int calculateImportance(String role, String name) {
        int importance = 5; // Default
        
        // High importance keywords
        if (name.contains("submit") || name.contains("login") || name.contains("buy") ||
            name.contains("checkout") || name.contains("continue")) {
            importance = 10;
        } else if (name.contains("search") || name.contains("sign up") || name.contains("register")) {
            importance = 9;
        } else if (role.equals("button")) {
            importance = 7;
        } else if (role.equals("link")) {
            importance = 6;
        } else if (role.contains("input")) {
            importance = 6;
        }
        
        // Decrease for generic labels
        if (name.contains("(no label)") || name.isEmpty()) {
            importance = Math.max(1, importance - 3);
        }
        
        return importance;
    }
    
    private String generateSampleValue(String fieldName) {
        if (fieldName.contains("email") || fieldName.contains("e-mail")) {
            return "test@example.com";
        }
        if (fieldName.contains("password") || fieldName.contains("pass")) {
            return "TestPassword123";
        }
        if (fieldName.contains("name")) {
            return "Test User";
        }
        if (fieldName.contains("phone")) {
            return "555-0100";
        }
        if (fieldName.contains("search")) {
            return "test query";
        }
        return "test value";
    }
    
    private List<String> identifyNavigationOptions(AccessibilityTree tree) {
        List<String> options = new ArrayList<>();
        
        for (AccessibilityNode node : tree.getInteractiveElements()) {
            if (node.getRole().equals("link")) {
                String name = node.getName().toLowerCase();
                if (name.contains("home") || name.contains("back") || 
                    name.contains("menu") || name.contains("nav")) {
                    options.add(node.getName());
                }
            }
        }
        
        return options;
    }
    
    private boolean detectErrorState(String url, String title, AccessibilityTree tree) {
        if (url.contains("error") || url.contains("404") || url.contains("500")) {
            return true;
        }
        if (title.toLowerCase().contains("error") || title.toLowerCase().contains("not found")) {
            return true;
        }
        
        // Check for error keywords in page content
        for (AccessibilityNode node : tree.getNodes()) {
            String name = node.getName().toLowerCase();
            if (name.contains("error") || name.contains("failed") || 
                name.contains("invalid") || name.contains("wrong")) {
                return true;
            }
        }
        
        return false;
    }
    
    private String assessUserExperience(ScreenUnderstanding understanding) {
        if (understanding.isErrorState()) {
            return "User is frustrated - encountered an error";
        }
        if (understanding.isDeadEnd()) {
            return "User feels stuck - no clear path forward";
        }
        if (understanding.getCtaElements().isEmpty()) {
            return "User is confused - unclear what to do next";
        }
        if (understanding.getCtaElements().size() > 10) {
            return "User may feel overwhelmed - too many options";
        }
        if (understanding.getCtaElements().stream().anyMatch(ActionableElement::isPrimaryCTA)) {
            return "User feels guided - clear primary action available";
        }
        return "User is neutral - exploring available options";
    }
}
