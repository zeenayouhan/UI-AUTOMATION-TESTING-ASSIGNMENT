package com.test.qa.ai.models;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents the complete flow map of the application
 */
public class FlowMap {
    private Map<String, FlowNode> nodes;
    private Map<String, FlowEdge> edges;
    private String startNodeId;
    private List<String> entryPoints;
    private List<String> exitPoints;
    private List<String> brokenPaths;
    private long explorationStartTime;
    private long explorationEndTime;
    
    public FlowMap() {
        this.nodes = new HashMap<>();
        this.edges = new HashMap<>();
        this.entryPoints = new ArrayList<>();
        this.exitPoints = new ArrayList<>();
        this.brokenPaths = new ArrayList<>();
        this.explorationStartTime = System.currentTimeMillis();
    }
    
    public void addNode(FlowNode node) {
        nodes.put(node.getId(), node);
        if (node.isEntryPoint()) {
            entryPoints.add(node.getId());
        }
        if (node.isExitPoint()) {
            exitPoints.add(node.getId());
        }
        if (node.isBrokenPath()) {
            brokenPaths.add(node.getId());
        }
    }
    
    public void addEdge(FlowEdge edge) {
        edges.put(edge.getId(), edge);
        
        // Update node connections
        FlowNode fromNode = nodes.get(edge.getFromNodeId());
        FlowNode toNode = nodes.get(edge.getToNodeId());
        
        if (fromNode != null) {
            fromNode.addOutgoingEdge(edge.getId());
        }
        if (toNode != null) {
            toNode.addIncomingEdge(edge.getId());
        }
    }
    
    public FlowNode getNode(String nodeId) {
        return nodes.get(nodeId);
    }
    
    public FlowEdge getEdge(String edgeId) {
        return edges.get(edgeId);
    }
    
    // Getters and Setters
    public Map<String, FlowNode> getNodes() {
        return nodes;
    }
    
    public Map<String, FlowEdge> getEdges() {
        return edges;
    }
    
    public String getStartNodeId() {
        return startNodeId;
    }
    
    public void setStartNodeId(String startNodeId) {
        this.startNodeId = startNodeId;
    }
    
    public List<String> getEntryPoints() {
        return entryPoints;
    }
    
    public List<String> getExitPoints() {
        return exitPoints;
    }
    
    public List<String> getBrokenPaths() {
        return brokenPaths;
    }
    
    public long getExplorationStartTime() {
        return explorationStartTime;
    }
    
    public long getExplorationEndTime() {
        return explorationEndTime;
    }
    
    public void setExplorationEndTime(long explorationEndTime) {
        this.explorationEndTime = explorationEndTime;
    }
    
    public int getTotalNodes() {
        return nodes.size();
    }
    
    public int getTotalEdges() {
        return edges.size();
    }
}
