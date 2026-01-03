package com.test.qa.ai.models;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Represents a node in the flow map (a screen state)
 */
public class FlowNode {
    private String id;
    private String screenPurpose;
    private String url;
    private String screenshotPath;
    private Set<String> incomingEdges;
    private Set<String> outgoingEdges;
    private boolean isEntryPoint;
    private boolean isExitPoint;
    private boolean isBrokenPath;
    private String brokenReason;
    private int visitCount;
    private Map<String, String> metadata;
    
    public FlowNode(String id, String screenPurpose, String url) {
        this.id = id;
        this.screenPurpose = screenPurpose;
        this.url = url;
        this.incomingEdges = new HashSet<>();
        this.outgoingEdges = new HashSet<>();
        this.isEntryPoint = false;
        this.isExitPoint = false;
        this.isBrokenPath = false;
        this.visitCount = 0;
        this.metadata = new HashMap<>();
    }
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getScreenPurpose() {
        return screenPurpose;
    }
    
    public void setScreenPurpose(String screenPurpose) {
        this.screenPurpose = screenPurpose;
    }
    
    public String getUrl() {
        return url;
    }
    
    public void setUrl(String url) {
        this.url = url;
    }
    
    public String getScreenshotPath() {
        return screenshotPath;
    }
    
    public void setScreenshotPath(String screenshotPath) {
        this.screenshotPath = screenshotPath;
    }
    
    public Set<String> getIncomingEdges() {
        return incomingEdges;
    }
    
    public void addIncomingEdge(String edgeId) {
        this.incomingEdges.add(edgeId);
    }
    
    public Set<String> getOutgoingEdges() {
        return outgoingEdges;
    }
    
    public void addOutgoingEdge(String edgeId) {
        this.outgoingEdges.add(edgeId);
    }
    
    public boolean isEntryPoint() {
        return isEntryPoint;
    }
    
    public void setEntryPoint(boolean entryPoint) {
        isEntryPoint = entryPoint;
    }
    
    public boolean isExitPoint() {
        return isExitPoint;
    }
    
    public void setExitPoint(boolean exitPoint) {
        isExitPoint = exitPoint;
    }
    
    public boolean isBrokenPath() {
        return isBrokenPath;
    }
    
    public void setBrokenPath(boolean brokenPath) {
        isBrokenPath = brokenPath;
    }
    
    public String getBrokenReason() {
        return brokenReason;
    }
    
    public void setBrokenReason(String brokenReason) {
        this.brokenReason = brokenReason;
    }
    
    public int getVisitCount() {
        return visitCount;
    }
    
    public void incrementVisitCount() {
        this.visitCount++;
    }
    
    public Map<String, String> getMetadata() {
        return metadata;
    }
    
    public void addMetadata(String key, String value) {
        this.metadata.put(key, value);
    }
}
