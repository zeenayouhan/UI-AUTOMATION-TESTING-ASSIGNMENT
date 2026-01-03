package com.test.qa.ai.models;

/**
 * Represents a decision made by AI for the next action to explore
 */
public class ExplorationAction {
    private ActionType actionType;
    private String targetLocator;
    private String inputValue;
    private String reasoning;
    private int priority;
    private boolean shouldTakeScreenshot;
    
    public enum ActionType {
        CLICK,
        TYPE,
        SELECT,
        NAVIGATE_BACK,
        SCROLL,
        WAIT,
        COMPLETE,  // Goal reached
        STUCK      // Cannot proceed
    }
    
    public ExplorationAction(ActionType actionType, String targetLocator, String reasoning) {
        this.actionType = actionType;
        this.targetLocator = targetLocator;
        this.reasoning = reasoning;
        this.shouldTakeScreenshot = true;
        this.priority = 5;
    }
    
    // Getters and Setters
    public ActionType getActionType() {
        return actionType;
    }
    
    public void setActionType(ActionType actionType) {
        this.actionType = actionType;
    }
    
    public String getTargetLocator() {
        return targetLocator;
    }
    
    public void setTargetLocator(String targetLocator) {
        this.targetLocator = targetLocator;
    }
    
    public String getInputValue() {
        return inputValue;
    }
    
    public void setInputValue(String inputValue) {
        this.inputValue = inputValue;
    }
    
    public String getReasoning() {
        return reasoning;
    }
    
    public void setReasoning(String reasoning) {
        this.reasoning = reasoning;
    }
    
    public int getPriority() {
        return priority;
    }
    
    public void setPriority(int priority) {
        this.priority = priority;
    }
    
    public boolean shouldTakeScreenshot() {
        return shouldTakeScreenshot;
    }
    
    public void setShouldTakeScreenshot(boolean shouldTakeScreenshot) {
        this.shouldTakeScreenshot = shouldTakeScreenshot;
    }
    
    @Override
    public String toString() {
        return String.format("Action: %s on '%s' - %s (priority: %d)", 
                           actionType, targetLocator, reasoning, priority);
    }
}
