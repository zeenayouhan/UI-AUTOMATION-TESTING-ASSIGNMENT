package com.test.qa.ai.flowmap;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.test.qa.ai.models.FlowEdge;
import com.test.qa.ai.models.FlowMap;
import com.test.qa.ai.models.FlowNode;
import com.test.qa.ai.models.UXFeedback;
import org.apache.log4j.Logger;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

/**
 * Generates various visualizations and exports of the flow map
 */
public class FlowMapGenerator {
    private static final Logger LOGGER = Logger.getLogger(FlowMapGenerator.class);
    private Gson gson;
    
    public FlowMapGenerator() {
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }
    
    /**
     * Export flow map to JSON format
     */
    public void exportToJson(FlowMap flowMap, String filepath) {
        try {
            FileWriter writer = new FileWriter(filepath);
            gson.toJson(flowMap, writer);
            writer.close();
            LOGGER.info("Flow map exported to JSON: " + filepath);
        } catch (IOException e) {
            LOGGER.error("Error exporting flow map to JSON", e);
        }
    }
    
    /**
     * Export flow map to Mermaid diagram format
     */
    public void exportToMermaid(FlowMap flowMap, String filepath) {
        try {
            FileWriter writer = new FileWriter(filepath);
            writer.write(generateMermaidDiagram(flowMap));
            writer.close();
            LOGGER.info("Flow map exported to Mermaid: " + filepath);
        } catch (IOException e) {
            LOGGER.error("Error exporting flow map to Mermaid", e);
        }
    }
    
    /**
     * Generate Mermaid diagram syntax
     */
    public String generateMermaidDiagram(FlowMap flowMap) {
        StringBuilder mermaid = new StringBuilder();
        mermaid.append("```mermaid\n");
        mermaid.append("graph TD\n");
        
        // Add nodes
        for (FlowNode node : flowMap.getNodes().values()) {
            String nodeId = sanitizeId(node.getId());
            String label = node.getScreenPurpose() + "\\n" + shortenUrl(node.getUrl());
            
            if (node.isEntryPoint()) {
                mermaid.append("    ").append(nodeId).append("([\"").append(label).append("\"])\n");
            } else if (node.isBrokenPath()) {
                mermaid.append("    ").append(nodeId).append("{\"").append(label).append("\\nBROKEN\"}").append("\n");
            } else {
                mermaid.append("    ").append(nodeId).append("[\"").append(label).append("\"]").append("\n");
            }
            
            // Apply styling
            if (node.isEntryPoint()) {
                mermaid.append("    style ").append(nodeId).append(" fill:#90EE90\n");
            } else if (node.isBrokenPath()) {
                mermaid.append("    style ").append(nodeId).append(" fill:#FFB6C6\n");
            }
        }
        
        mermaid.append("\n");
        
        // Add edges
        for (FlowEdge edge : flowMap.getEdges().values()) {
            String fromId = sanitizeId(edge.getFromNodeId());
            String toId = sanitizeId(edge.getToNodeId());
            String label = edge.getActionLabel() != null ? edge.getActionLabel() : edge.getActionTaken();
            
            mermaid.append("    ").append(fromId).append(" -->|")
                   .append(label).append("| ").append(toId).append("\n");
        }
        
        mermaid.append("```\n");
        return mermaid.toString();
    }
    
    /**
     * Export flow map to DOT format (Graphviz)
     */
    public void exportToDot(FlowMap flowMap, String filepath) {
        try {
            FileWriter writer = new FileWriter(filepath);
            writer.write(generateDotDiagram(flowMap));
            writer.close();
            LOGGER.info("Flow map exported to DOT: " + filepath);
        } catch (IOException e) {
            LOGGER.error("Error exporting flow map to DOT", e);
        }
    }
    
    /**
     * Generate DOT diagram (Graphviz format)
     */
    public String generateDotDiagram(FlowMap flowMap) {
        StringBuilder dot = new StringBuilder();
        dot.append("digraph FlowMap {\n");
        dot.append("    rankdir=TB;\n");
        dot.append("    node [shape=box, style=rounded];\n\n");
        
        // Add nodes
        for (FlowNode node : flowMap.getNodes().values()) {
            String nodeId = sanitizeId(node.getId());
            String label = node.getScreenPurpose() + "\\n" + shortenUrl(node.getUrl());
            
            dot.append("    ").append(nodeId).append(" [label=\"").append(label).append("\"");
            
            if (node.isEntryPoint()) {
                dot.append(", color=green, penwidth=2");
            } else if (node.isBrokenPath()) {
                dot.append(", color=red, style=filled, fillcolor=lightpink");
            }
            
            dot.append("];\n");
        }
        
        dot.append("\n");
        
        // Add edges
        for (FlowEdge edge : flowMap.getEdges().values()) {
            String fromId = sanitizeId(edge.getFromNodeId());
            String toId = sanitizeId(edge.getToNodeId());
            String label = edge.getActionLabel() != null ? edge.getActionLabel() : edge.getActionTaken();
            
            dot.append("    ").append(fromId).append(" -> ").append(toId)
               .append(" [label=\"").append(label).append("\"];\n");
        }
        
        dot.append("}\n");
        return dot.toString();
    }
    
    /**
     * Export comprehensive HTML report
     */
    public void exportToHtmlReport(FlowMap flowMap, List<UXFeedback> feedbackList, String filepath) {
        try {
            FileWriter writer = new FileWriter(filepath);
            writer.write(generateHtmlReport(flowMap, feedbackList));
            writer.close();
            LOGGER.info("HTML report exported: " + filepath);
        } catch (IOException e) {
            LOGGER.error("Error exporting HTML report", e);
        }
    }
    
    /**
     * Generate HTML report with embedded Mermaid diagram
     */
    private String generateHtmlReport(FlowMap flowMap, List<UXFeedback> feedbackList) {
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>\n<html>\n<head>\n");
        html.append("    <meta charset='UTF-8'>\n");
        html.append("    <title>AI Exploratory Testing Report</title>\n");
        html.append("    <script src='https://cdn.jsdelivr.net/npm/mermaid/dist/mermaid.min.js'></script>\n");
        html.append("    <style>\n");
        html.append("        body { font-family: Arial, sans-serif; margin: 20px; background: #f5f5f5; }\n");
        html.append("        .container { max-width: 1200px; margin: 0 auto; background: white; padding: 20px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }\n");
        html.append("        h1 { color: #333; border-bottom: 3px solid #4CAF50; padding-bottom: 10px; }\n");
        html.append("        h2 { color: #666; margin-top: 30px; }\n");
        html.append("        .stats { display: grid; grid-template-columns: repeat(3, 1fr); gap: 15px; margin: 20px 0; }\n");
        html.append("        .stat-card { background: #f9f9f9; padding: 15px; border-radius: 5px; border-left: 4px solid #4CAF50; }\n");
        html.append("        .stat-value { font-size: 2em; font-weight: bold; color: #4CAF50; }\n");
        html.append("        .stat-label { color: #666; font-size: 0.9em; }\n");
        html.append("        .feedback-item { background: #fff; border-left: 4px solid #ff9800; padding: 15px; margin: 10px 0; border-radius: 3px; }\n");
        html.append("        .feedback-severe { border-left-color: #f44336; }\n");
        html.append("        .feedback-moderate { border-left-color: #ff9800; }\n");
        html.append("        .feedback-low { border-left-color: #4CAF50; }\n");
        html.append("        .screen-list { list-style: none; padding: 0; }\n");
        html.append("        .screen-item { background: #f9f9f9; padding: 10px; margin: 5px 0; border-radius: 3px; }\n");
        html.append("        .broken { background: #ffebee; }\n");
        html.append("        .mermaid { background: white; padding: 20px; margin: 20px 0; }\n");
        html.append("    </style>\n");
        html.append("</head>\n<body>\n");
        html.append("<div class='container'>\n");
        
        // Header
        html.append("    <h1>🤖 AI Exploratory Testing Report</h1>\n");
        html.append("    <p><strong>Generated:</strong> ").append(new java.util.Date()).append("</p>\n");
        
        // Statistics
        html.append("    <h2>📊 Exploration Statistics</h2>\n");
        html.append("    <div class='stats'>\n");
        html.append("        <div class='stat-card'>\n");
        html.append("            <div class='stat-value'>").append(flowMap.getTotalNodes()).append("</div>\n");
        html.append("            <div class='stat-label'>Screens Discovered</div>\n");
        html.append("        </div>\n");
        html.append("        <div class='stat-card'>\n");
        html.append("            <div class='stat-value'>").append(flowMap.getTotalEdges()).append("</div>\n");
        html.append("            <div class='stat-label'>Transitions</div>\n");
        html.append("        </div>\n");
        html.append("        <div class='stat-card'>\n");
        html.append("            <div class='stat-value'>").append(flowMap.getBrokenPaths().size()).append("</div>\n");
        html.append("            <div class='stat-label'>Broken Paths</div>\n");
        html.append("        </div>\n");
        html.append("    </div>\n");
        
        // Flow diagram
        html.append("    <h2>🗺️ Application Flow Map</h2>\n");
        html.append("    <div class='mermaid'>\n");
        html.append(generateMermaidDiagram(flowMap).replace("```mermaid\n", "").replace("```\n", ""));
        html.append("    </div>\n");
        
        // Screen list
        html.append("    <h2>📱 Discovered Screens</h2>\n");
        html.append("    <ul class='screen-list'>\n");
        for (FlowNode node : flowMap.getNodes().values()) {
            String className = node.isBrokenPath() ? "screen-item broken" : "screen-item";
            html.append("        <li class='").append(className).append("'>\n");
            html.append("            <strong>").append(node.getScreenPurpose()).append("</strong><br>\n");
            html.append("            URL: <code>").append(node.getUrl()).append("</code><br>\n");
            html.append("            Visits: ").append(node.getVisitCount());
            if (node.isBrokenPath()) {
                html.append(" | ⚠️ <strong>BROKEN:</strong> ").append(node.getBrokenReason());
            }
            html.append("\n        </li>\n");
        }
        html.append("    </ul>\n");
        
        // UX Feedback
        html.append("    <h2>💡 UX Feedback</h2>\n");
        if (feedbackList.isEmpty()) {
            html.append("    <p>No feedback generated.</p>\n");
        } else {
            for (UXFeedback feedback : feedbackList) {
                String severity = feedback.getSeverityLevel() >= 8 ? "feedback-severe" :
                                 feedback.getSeverityLevel() >= 5 ? "feedback-moderate" : "feedback-low";
                html.append("    <div class='feedback-item ").append(severity).append("'>\n");
                html.append("        <strong>").append(feedback.getFeedbackType())
                    .append("</strong> (Severity: ").append(feedback.getSeverityLevel()).append("/10)<br>\n");
                html.append("        ").append(feedback.getMessage()).append("<br>\n");
                html.append("        <small>URL: ").append(feedback.getScreenUrl()).append("</small>\n");
                if (!feedback.getSuggestedImprovements().isEmpty()) {
                    html.append("        <br><strong>Suggestions:</strong>\n");
                    html.append("        <ul>\n");
                    for (String improvement : feedback.getSuggestedImprovements()) {
                        html.append("            <li>").append(improvement).append("</li>\n");
                    }
                    html.append("        </ul>\n");
                }
                html.append("    </div>\n");
            }
        }
        
        html.append("</div>\n");
        html.append("<script>mermaid.initialize({ startOnLoad: true });</script>\n");
        html.append("</body>\n</html>");
        
        return html.toString();
    }
    
    /**
     * Export all formats
     */
    public void exportAll(FlowMap flowMap, List<UXFeedback> feedbackList, String outputDirectory) {
        File dir = new File(outputDirectory);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        
        exportToJson(flowMap, outputDirectory + "/flowmap.json");
        exportToMermaid(flowMap, outputDirectory + "/flowmap.mmd");
        exportToDot(flowMap, outputDirectory + "/flowmap.dot");
        exportToHtmlReport(flowMap, feedbackList, outputDirectory + "/report.html");
        
        LOGGER.info("All flow map exports completed in: " + outputDirectory);
    }
    
    // Helper methods
    
    private String sanitizeId(String id) {
        return id.replaceAll("[^a-zA-Z0-9_]", "_");
    }
    
    private String shortenUrl(String url) {
        if (url.length() > 50) {
            return url.substring(0, 47) + "...";
        }
        return url;
    }
}
