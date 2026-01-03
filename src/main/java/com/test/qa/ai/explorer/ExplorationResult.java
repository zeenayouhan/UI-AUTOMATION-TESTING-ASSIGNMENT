package com.test.qa.ai.explorer;

import com.test.qa.ai.models.FlowMap;
import com.test.qa.ai.models.UXFeedback;

import java.util.List;

/**
 * Result of an AI exploration session
 */
public class ExplorationResult {
    private FlowMap flowMap;
    private List<UXFeedback> uxFeedback;
    private String summary;
    private boolean successful;
    
    public ExplorationResult(FlowMap flowMap, List<UXFeedback> uxFeedback, String summary) {
        this.flowMap = flowMap;
        this.uxFeedback = uxFeedback;
        this.summary = summary;
        this.successful = true;
    }
    
    // Getters and Setters
    public FlowMap getFlowMap() {
        return flowMap;
    }
    
    public void setFlowMap(FlowMap flowMap) {
        this.flowMap = flowMap;
    }
    
    public List<UXFeedback> getUxFeedback() {
        return uxFeedback;
    }
    
    public void setUxFeedback(List<UXFeedback> uxFeedback) {
        this.uxFeedback = uxFeedback;
    }
    
    public String getSummary() {
        return summary;
    }
    
    public void setSummary(String summary) {
        this.summary = summary;
    }
    
    public boolean isSuccessful() {
        return successful;
    }
    
    public void setSuccessful(boolean successful) {
        this.successful = successful;
    }
}
