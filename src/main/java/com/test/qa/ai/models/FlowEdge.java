package com.test.qa.ai.models;

/**
 * Represents an edge in the flow map (a transition between screens)
 */
public class FlowEdge {
    private String id;
    private String fromNodeId;
    private String toNodeId;
    private String actionTaken;
    private String actionLabel;
    private boolean isSuccessful;
    private String errorMessage;
    private long durationMs;
    
    public FlowEdge(String fromNodeId, String toNodeId, String actionTaken) {
        this.id = fromNodeId + "_to_" + toNodeId + "_" + System.currentTimeMillis();
        this.fromNodeId = fromNodeId;
        this.toNodeId = toNodeId;
        this.actionTaken = actionTaken;
        this.isSuccessful = true;
    }
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getFromNodeId() {
        return fromNodeId;
    }
    
    public void setFromNodeId(String fromNodeId) {
        this.fromNodeId = fromNodeId;
    }
    
    public String getToNodeId() {
        return toNodeId;
    }
    
    public void setToNodeId(String toNodeId) {
        this.toNodeId = toNodeId;
    }
    
    public String getActionTaken() {
        return actionTaken;
    }
    
    public void setActionTaken(String actionTaken) {
        this.actionTaken = actionTaken;
    }
    
    public String getActionLabel() {
        return actionLabel;
    }
    
    public void setActionLabel(String actionLabel) {
        this.actionLabel = actionLabel;
    }
    
    public boolean isSuccessful() {
        return isSuccessful;
    }
    
    public void setSuccessful(boolean successful) {
        isSuccessful = successful;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    
    public long getDurationMs() {
        return durationMs;
    }
    
    public void setDurationMs(long durationMs) {
        this.durationMs = durationMs;
    }
}
