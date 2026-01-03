package com.test.qa.ai.models;

/**
 * Represents an element that can be interacted with
 */
public class ActionableElement {
    private String elementType;  // button, link, input, dropdown, etc.
    private String label;
    private String locator;
    private int importance;  // 1-10 scale, higher = more important CTA
    private String expectedAction;  // click, type, select, etc.
    private String suggestedValue;  // For input fields
    private boolean isPrimaryCTA;
    
    public ActionableElement(String elementType, String label, String locator, int importance) {
        this.elementType = elementType;
        this.label = label;
        this.locator = locator;
        this.importance = importance;
        this.isPrimaryCTA = false;
    }
    
    // Getters and Setters
    public String getElementType() {
        return elementType;
    }
    
    public void setElementType(String elementType) {
        this.elementType = elementType;
    }
    
    public String getLabel() {
        return label;
    }
    
    public void setLabel(String label) {
        this.label = label;
    }
    
    public String getLocator() {
        return locator;
    }
    
    public void setLocator(String locator) {
        this.locator = locator;
    }
    
    public int getImportance() {
        return importance;
    }
    
    public void setImportance(int importance) {
        this.importance = importance;
    }
    
    public String getExpectedAction() {
        return expectedAction;
    }
    
    public void setExpectedAction(String expectedAction) {
        this.expectedAction = expectedAction;
    }
    
    public String getSuggestedValue() {
        return suggestedValue;
    }
    
    public void setSuggestedValue(String suggestedValue) {
        this.suggestedValue = suggestedValue;
    }
    
    public boolean isPrimaryCTA() {
        return isPrimaryCTA;
    }
    
    public void setPrimaryCTA(boolean primaryCTA) {
        isPrimaryCTA = primaryCTA;
    }
    
    @Override
    public String toString() {
        return String.format("%s '%s' (importance: %d, primary: %s)", 
                           elementType, label, importance, isPrimaryCTA);
    }
}
