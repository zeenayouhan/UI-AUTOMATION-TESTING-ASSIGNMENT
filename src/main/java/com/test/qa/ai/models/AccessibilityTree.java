package com.test.qa.ai.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the accessibility tree of a web page
 */
public class AccessibilityTree {
    private List<AccessibilityNode> nodes;
    private int totalInteractiveElements;
    
    public AccessibilityTree() {
        this.nodes = new ArrayList<>();
        this.totalInteractiveElements = 0;
    }
    
    public void addNode(AccessibilityNode node) {
        nodes.add(node);
        if (node.isInteractive()) {
            totalInteractiveElements++;
        }
    }
    
    public List<AccessibilityNode> getNodes() {
        return nodes;
    }
    
    public void setNodes(List<AccessibilityNode> nodes) {
        this.nodes = nodes;
        this.totalInteractiveElements = (int) nodes.stream()
            .filter(AccessibilityNode::isInteractive)
            .count();
    }
    
    public int getTotalInteractiveElements() {
        return totalInteractiveElements;
    }
    
    public List<AccessibilityNode> getInteractiveElements() {
        List<AccessibilityNode> interactive = new ArrayList<>();
        for (AccessibilityNode node : nodes) {
            if (node.isInteractive()) {
                interactive.add(node);
            }
        }
        return interactive;
    }
    
    /**
     * Generate a simplified text representation for AI consumption
     */
    public String toSimplifiedText() {
        StringBuilder sb = new StringBuilder();
        sb.append("Accessibility Tree:\n");
        for (AccessibilityNode node : nodes) {
            sb.append(node.toString()).append("\n");
        }
        return sb.toString();
    }
}
