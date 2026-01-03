package com.test.qa.ai.analyzer;

import com.test.qa.ai.models.*;
import org.apache.commons.codec.binary.Base64;
import org.apache.log4j.Logger;
import org.openqa.selenium.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

/**
 * Captures and analyzes screen state including screenshots and accessibility tree
 */
public class ScreenAnalyzer {
    private static final Logger LOGGER = Logger.getLogger(ScreenAnalyzer.class);
    private WebDriver driver;
    
    public ScreenAnalyzer(WebDriver driver) {
        this.driver = driver;
    }
    
    /**
     * Capture the complete screen context
     */
    public ScreenContext captureScreenContext() {
        try {
            String screenshot = captureScreenshotAsBase64();
            String url = driver.getCurrentUrl();
            String title = driver.getTitle();
            AccessibilityTree tree = buildAccessibilityTree();
            
            return new ScreenContext(screenshot, url, title, tree);
        } catch (Exception e) {
            LOGGER.error("Error capturing screen context", e);
            throw new RuntimeException("Failed to capture screen context", e);
        }
    }
    
    /**
     * Capture screenshot as base64 string
     */
    public String captureScreenshotAsBase64() {
        try {
            TakesScreenshot screenshotDriver = (TakesScreenshot) driver;
            byte[] screenshotBytes = screenshotDriver.getScreenshotAs(OutputType.BYTES);
            return Base64.encodeBase64String(screenshotBytes);
        } catch (Exception e) {
            LOGGER.error("Error capturing screenshot", e);
            return "";
        }
    }
    
    /**
     * Save screenshot to file
     */
    public String saveScreenshot(String filepath) {
        try {
            File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            File destination = new File(filepath);
            Files.copy(screenshot.toPath(), destination.toPath());
            LOGGER.info("Screenshot saved to: " + filepath);
            return filepath;
        } catch (IOException e) {
            LOGGER.error("Error saving screenshot", e);
            return null;
        }
    }
    
    /**
     * Build accessibility tree from current page
     */
    public AccessibilityTree buildAccessibilityTree() {
        AccessibilityTree tree = new AccessibilityTree();
        
        try {
            // Get all interactive elements
            List<WebElement> allElements = driver.findElements(By.xpath("//*"));
            
            for (WebElement element : allElements) {
                try {
                    String tagName = element.getTagName();
                    boolean isInteractive = isElementInteractive(tagName, element);
                    boolean isVisible = element.isDisplayed();
                    
                    // Only add visible or interactive elements to reduce noise
                    if (isVisible || isInteractive) {
                        String role = determineRole(tagName, element);
                        String name = getElementName(element);
                        String locator = generateLocator(element);
                        
                        AccessibilityNode node = new AccessibilityNode(
                            role, name, tagName, isInteractive, isVisible, locator
                        );
                        
                        // Add important attributes
                        addElementAttributes(element, node);
                        
                        tree.addNode(node);
                    }
                } catch (StaleElementReferenceException e) {
                    // Element no longer in DOM, skip it
                    continue;
                }
            }
            
            LOGGER.info("Built accessibility tree with " + tree.getNodes().size() + 
                       " nodes (" + tree.getTotalInteractiveElements() + " interactive)");
            
        } catch (Exception e) {
            LOGGER.error("Error building accessibility tree", e);
        }
        
        return tree;
    }
    
    /**
     * Determine if element is interactive
     */
    private boolean isElementInteractive(String tagName, WebElement element) {
        if (tagName.equalsIgnoreCase("a") || 
            tagName.equalsIgnoreCase("button") ||
            tagName.equalsIgnoreCase("input") ||
            tagName.equalsIgnoreCase("select") ||
            tagName.equalsIgnoreCase("textarea")) {
            return true;
        }
        
        // Check for click handlers
        try {
            String onclick = element.getAttribute("onclick");
            String role = element.getAttribute("role");
            if (onclick != null && !onclick.isEmpty()) {
                return true;
            }
            if (role != null && (role.equalsIgnoreCase("button") || role.equalsIgnoreCase("link"))) {
                return true;
            }
        } catch (Exception e) {
            // Ignore
        }
        
        return false;
    }
    
    /**
     * Determine element role
     */
    private String determineRole(String tagName, WebElement element) {
        // Check explicit ARIA role first
        try {
            String role = element.getAttribute("role");
            if (role != null && !role.isEmpty()) {
                return role;
            }
        } catch (Exception e) {
            // Ignore
        }
        
        // Infer from tag name
        switch (tagName.toLowerCase()) {
            case "button":
                return "button";
            case "a":
                return "link";
            case "input":
                String type = element.getAttribute("type");
                return "input:" + (type != null ? type : "text");
            case "select":
                return "dropdown";
            case "textarea":
                return "textarea";
            case "h1":
            case "h2":
            case "h3":
            case "h4":
            case "h5":
            case "h6":
                return "heading";
            case "img":
                return "image";
            case "form":
                return "form";
            default:
                return "generic";
        }
    }
    
    /**
     * Get meaningful name for element
     */
    private String getElementName(WebElement element) {
        try {
            // Try different strategies to get a meaningful name
            String text = element.getText();
            if (text != null && !text.trim().isEmpty() && text.length() < 100) {
                return text.trim();
            }
            
            String value = element.getAttribute("value");
            if (value != null && !value.trim().isEmpty()) {
                return value.trim();
            }
            
            String placeholder = element.getAttribute("placeholder");
            if (placeholder != null && !placeholder.trim().isEmpty()) {
                return placeholder.trim();
            }
            
            String ariaLabel = element.getAttribute("aria-label");
            if (ariaLabel != null && !ariaLabel.trim().isEmpty()) {
                return ariaLabel.trim();
            }
            
            String alt = element.getAttribute("alt");
            if (alt != null && !alt.trim().isEmpty()) {
                return alt.trim();
            }
            
            String id = element.getAttribute("id");
            if (id != null && !id.trim().isEmpty()) {
                return "#" + id.trim();
            }
            
            return "(no label)";
        } catch (Exception e) {
            return "(error)";
        }
    }
    
    /**
     * Generate a unique locator for the element
     */
    private String generateLocator(WebElement element) {
        try {
            // Try ID first
            String id = element.getAttribute("id");
            if (id != null && !id.isEmpty()) {
                return "id=" + id;
            }
            
            // Try name
            String name = element.getAttribute("name");
            if (name != null && !name.isEmpty()) {
                return "name=" + name;
            }
            
            // Try class if unique enough
            String className = element.getAttribute("class");
            if (className != null && !className.isEmpty() && !className.contains(" ")) {
                return "class=" + className;
            }
            
            // Fall back to tag name with text
            String text = element.getText();
            if (text != null && !text.isEmpty() && text.length() < 50) {
                return element.getTagName() + "[text='" + text + "']";
            }
            
            return element.getTagName() + "[" + element.hashCode() + "]";
        } catch (Exception e) {
            return "unknown";
        }
    }
    
    /**
     * Add relevant attributes to the node
     */
    private void addElementAttributes(WebElement element, AccessibilityNode node) {
        try {
            String type = element.getAttribute("type");
            if (type != null && !type.isEmpty()) {
                node.addAttribute("type=" + type);
            }
            
            String href = element.getAttribute("href");
            if (href != null && !href.isEmpty()) {
                node.addAttribute("href=" + href);
            }
            
            String disabled = element.getAttribute("disabled");
            if (disabled != null) {
                node.addAttribute("disabled");
            }
            
            String required = element.getAttribute("required");
            if (required != null) {
                node.addAttribute("required");
            }
        } catch (Exception e) {
            // Ignore errors
        }
    }
}
