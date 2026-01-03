package com.test.qa.ai.models;

import java.util.List;
import java.util.Map;

/**
 * Represents the current screen context including visual and structural information
 */
public class ScreenContext {
    private String screenshotBase64;
    private String pageUrl;
    private String pageTitle;
    private AccessibilityTree accessibilityTree;
    private Map<String, String> metadata;
    private long timestamp;
    
    public ScreenContext(String screenshotBase64, String pageUrl, String pageTitle, 
                        AccessibilityTree accessibilityTree) {
        this.screenshotBase64 = screenshotBase64;
        this.pageUrl = pageUrl;
        this.pageTitle = pageTitle;
        this.accessibilityTree = accessibilityTree;
        this.timestamp = System.currentTimeMillis();
    }
    
    // Getters and Setters
    public String getScreenshotBase64() {
        return screenshotBase64;
    }
    
    public void setScreenshotBase64(String screenshotBase64) {
        this.screenshotBase64 = screenshotBase64;
    }
    
    public String getPageUrl() {
        return pageUrl;
    }
    
    public void setPageUrl(String pageUrl) {
        this.pageUrl = pageUrl;
    }
    
    public String getPageTitle() {
        return pageTitle;
    }
    
    public void setPageTitle(String pageTitle) {
        this.pageTitle = pageTitle;
    }
    
    public AccessibilityTree getAccessibilityTree() {
        return accessibilityTree;
    }
    
    public void setAccessibilityTree(AccessibilityTree accessibilityTree) {
        this.accessibilityTree = accessibilityTree;
    }
    
    public Map<String, String> getMetadata() {
        return metadata;
    }
    
    public void setMetadata(Map<String, String> metadata) {
        this.metadata = metadata;
    }
    
    public long getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
