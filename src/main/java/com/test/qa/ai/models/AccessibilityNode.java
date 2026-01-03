package com.test.qa.ai.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a single node in the accessibility tree
 */
public class AccessibilityNode {
    private String role;
    private String name;
    private String value;
    private String tagName;
    private boolean isInteractive;
    private boolean isVisible;
    private String locator;
    private List<String> attributes;
    private int level;
    
    public AccessibilityNode(String role, String name, String tagName, 
                            boolean isInteractive, boolean isVisible, String locator) {
        this.role = role;
        this.name = name;
        this.tagName = tagName;
        this.isInteractive = isInteractive;
        this.isVisible = isVisible;
        this.locator = locator;
        this.attributes = new ArrayList<>();
        this.level = 0;
    }
    
    // Getters and Setters
    public String getRole() {
        return role;
    }
    
    public void setRole(String role) {
        this.role = role;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getValue() {
        return value;
    }
    
    public void setValue(String value) {
        this.value = value;
    }
    
    public String getTagName() {
        return tagName;
    }
    
    public void setTagName(String tagName) {
        this.tagName = tagName;
    }
    
    public boolean isInteractive() {
        return isInteractive;
    }
    
    public void setInteractive(boolean interactive) {
        isInteractive = interactive;
    }
    
    public boolean isVisible() {
        return isVisible;
    }
    
    public void setVisible(boolean visible) {
        isVisible = visible;
    }
    
    public String getLocator() {
        return locator;
    }
    
    public void setLocator(String locator) {
        this.locator = locator;
    }
    
    public List<String> getAttributes() {
        return attributes;
    }
    
    public void setAttributes(List<String> attributes) {
        this.attributes = attributes;
    }
    
    public void addAttribute(String attribute) {
        this.attributes.add(attribute);
    }
    
    public int getLevel() {
        return level;
    }
    
    public void setLevel(int level) {
        this.level = level;
    }
    
    @Override
    public String toString() {
        String indent = "  ".repeat(level);
        return String.format("%s[%s] %s (tag: %s, interactive: %s, visible: %s, locator: %s)", 
                           indent, role, name, tagName, isInteractive, isVisible, locator);
    }
}
