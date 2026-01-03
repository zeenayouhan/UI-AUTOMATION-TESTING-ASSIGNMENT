package com.test.qa.ai.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents human-style feedback about the user experience
 */
public class UXFeedback {
    private String screenId;
    private String screenUrl;
    private FeedbackType feedbackType;
    private String message;
    private int severityLevel; // 1-10, higher = more severe
    private List<String> suggestedImprovements;
    private String context;
    
    public enum FeedbackType {
        CONFUSION,           // "User feels stuck here"
        TOO_MANY_STEPS,     // "Too many steps to complete task"
        UNCLEAR_CTA,        // "CTA unclear"
        BROKEN_FLOW,        // "Dead end / broken navigation"
        POSITIVE,           // "Good flow, clear purpose"
        ACCESSIBILITY_ISSUE, // "Missing labels, poor contrast"
        COGNITIVE_LOAD      // "Too much information, overwhelming"
    }
    
    public UXFeedback(String screenId, String screenUrl, FeedbackType feedbackType, String message) {
        this.screenId = screenId;
        this.screenUrl = screenUrl;
        this.feedbackType = feedbackType;
        this.message = message;
        this.suggestedImprovements = new ArrayList<>();
        this.severityLevel = 5;
    }
    
    // Getters and Setters
    public String getScreenId() {
        return screenId;
    }
    
    public void setScreenId(String screenId) {
        this.screenId = screenId;
    }
    
    public String getScreenUrl() {
        return screenUrl;
    }
    
    public void setScreenUrl(String screenUrl) {
        this.screenUrl = screenUrl;
    }
    
    public FeedbackType getFeedbackType() {
        return feedbackType;
    }
    
    public void setFeedbackType(FeedbackType feedbackType) {
        this.feedbackType = feedbackType;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public int getSeverityLevel() {
        return severityLevel;
    }
    
    public void setSeverityLevel(int severityLevel) {
        this.severityLevel = severityLevel;
    }
    
    public List<String> getSuggestedImprovements() {
        return suggestedImprovements;
    }
    
    public void addSuggestedImprovement(String improvement) {
        this.suggestedImprovements.add(improvement);
    }
    
    public String getContext() {
        return context;
    }
    
    public void setContext(String context) {
        this.context = context;
    }
    
    @Override
    public String toString() {
        return String.format("[%s - Severity %d] %s\n  Context: %s\n  Improvements: %s",
                           feedbackType, severityLevel, message, context, 
                           String.join(", ", suggestedImprovements));
    }
}
