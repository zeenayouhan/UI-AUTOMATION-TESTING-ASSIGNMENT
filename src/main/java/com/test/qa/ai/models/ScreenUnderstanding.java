package com.test.qa.ai.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents AI's understanding of the current screen
 */
public class ScreenUnderstanding {
    private String screenPurpose; // login, list, detail, error, form, etc.
    private String primaryGoal;   // What user should accomplish on this screen
    private List<ActionableElement> ctaElements; // Call-to-action elements
    private List<String> navigationOptions;
    private boolean isErrorState;
    private boolean isDeadEnd;
    private String userExperience;  // User feeling/confusion level
    private double confidenceScore;
    private String reasoning;
    
    public ScreenUnderstanding() {
        this.ctaElements = new ArrayList<>();
        this.navigationOptions = new ArrayList<>();
        this.isErrorState = false;
        this.isDeadEnd = false;
        this.confidenceScore = 0.0;
    }
    
    // Getters and Setters
    public String getScreenPurpose() {
        return screenPurpose;
    }
    
    public void setScreenPurpose(String screenPurpose) {
        this.screenPurpose = screenPurpose;
    }
    
    public String getPrimaryGoal() {
        return primaryGoal;
    }
    
    public void setPrimaryGoal(String primaryGoal) {
        this.primaryGoal = primaryGoal;
    }
    
    public List<ActionableElement> getCtaElements() {
        return ctaElements;
    }
    
    public void setCtaElements(List<ActionableElement> ctaElements) {
        this.ctaElements = ctaElements;
    }
    
    public void addCtaElement(ActionableElement element) {
        this.ctaElements.add(element);
    }
    
    public List<String> getNavigationOptions() {
        return navigationOptions;
    }
    
    public void setNavigationOptions(List<String> navigationOptions) {
        this.navigationOptions = navigationOptions;
    }
    
    public void addNavigationOption(String option) {
        this.navigationOptions.add(option);
    }
    
    public boolean isErrorState() {
        return isErrorState;
    }
    
    public void setErrorState(boolean errorState) {
        isErrorState = errorState;
    }
    
    public boolean isDeadEnd() {
        return isDeadEnd;
    }
    
    public void setDeadEnd(boolean deadEnd) {
        isDeadEnd = deadEnd;
    }
    
    public String getUserExperience() {
        return userExperience;
    }
    
    public void setUserExperience(String userExperience) {
        this.userExperience = userExperience;
    }
    
    public double getConfidenceScore() {
        return confidenceScore;
    }
    
    public void setConfidenceScore(double confidenceScore) {
        this.confidenceScore = confidenceScore;
    }
    
    public String getReasoning() {
        return reasoning;
    }
    
    public void setReasoning(String reasoning) {
        this.reasoning = reasoning;
    }
}
