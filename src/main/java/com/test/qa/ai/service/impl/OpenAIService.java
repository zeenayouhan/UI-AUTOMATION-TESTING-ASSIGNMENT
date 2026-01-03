package com.test.qa.ai.service.impl;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.test.qa.ai.models.*;
import com.test.qa.ai.service.AIService;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.apache.log4j.Logger;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.*;

/**
 * OpenAI GPT-4 Vision implementation of AIService
 * 
 * USAGE:
 * 1. Get API key from https://platform.openai.com/api-keys
 * 2. Set environment variable: export OPENAI_API_KEY=your-key
 * 3. Use: AIService ai = new OpenAIService(System.getenv("OPENAI_API_KEY"));
 * 
 * NOTE: This is a template implementation. You'll need to:
 * - Add proper error handling
 * - Implement response parsing
 * - Handle rate limiting
 * - Add retry logic
 */
public class OpenAIService implements AIService {
    private static final Logger LOGGER = Logger.getLogger(OpenAIService.class);
    private static final String OPENAI_API_URL = "https://api.openai.com/v1/chat/completions";
    
    private String apiKey;
    private String model;
    private Gson gson;
    
    public OpenAIService(String apiKey) {
        this(apiKey, "gpt-4-vision-preview");
    }
    
    public OpenAIService(String apiKey, String model) {
        this.apiKey = apiKey;
        this.model = model;
        this.gson = new Gson();
    }
    
    @Override
    public ScreenUnderstanding analyzeScreen(ScreenContext context) {
        LOGGER.info("Analyzing screen with OpenAI GPT-4 Vision...");
        
        try {
            // Build prompt
            String prompt = buildScreenAnalysisPrompt(context);
            
            // Call OpenAI API
            String response = callOpenAIVision(
                prompt,
                context.getScreenshotBase64()
            );
            
            // Parse response into ScreenUnderstanding
            return parseScreenUnderstanding(response, context);
            
        } catch (Exception e) {
            LOGGER.error("Error analyzing screen with OpenAI", e);
            // Fallback to mock analysis
            return new MockAIService().analyzeScreen(context);
        }
    }
    
    @Override
    public ExplorationAction decideNextAction(ScreenContext context,
                                             ScreenUnderstanding understanding,
                                             String goal,
                                             Set<String> visitedScreens) {
        LOGGER.info("Deciding next action with OpenAI...");
        
        try {
            String prompt = buildActionDecisionPrompt(context, understanding, goal, visitedScreens);
            String response = callOpenAI(prompt);
            return parseExplorationAction(response);
            
        } catch (Exception e) {
            LOGGER.error("Error deciding action with OpenAI", e);
            return new MockAIService().decideNextAction(context, understanding, goal, visitedScreens);
        }
    }
    
    @Override
    public UXFeedback generateUXFeedback(ScreenContext context,
                                        ScreenUnderstanding understanding,
                                        FlowNode flowNode) {
        try {
            String prompt = buildUXFeedbackPrompt(context, understanding, flowNode);
            String response = callOpenAI(prompt);
            return parseUXFeedback(response, context, flowNode);
            
        } catch (Exception e) {
            LOGGER.error("Error generating UX feedback with OpenAI", e);
            return new MockAIService().generateUXFeedback(context, understanding, flowNode);
        }
    }
    
    @Override
    public boolean isStuckOrErrorState(ScreenContext context, ScreenUnderstanding understanding) {
        return understanding.isErrorState() || understanding.isDeadEnd();
    }
    
    @Override
    public String generateExplorationSummary(FlowMap flowMap, List<UXFeedback> feedbackList) {
        try {
            String prompt = buildSummaryPrompt(flowMap, feedbackList);
            return callOpenAI(prompt);
        } catch (Exception e) {
            LOGGER.error("Error generating summary with OpenAI", e);
            return new MockAIService().generateExplorationSummary(flowMap, feedbackList);
        }
    }
    
    // ========================================================================
    // OPENAI API INTERACTION
    // ========================================================================
    
    /**
     * Call OpenAI API with vision capabilities
     */
    private String callOpenAIVision(String prompt, String base64Image) throws Exception {
        CloseableHttpClient client = HttpClients.createDefault();
        HttpPost post = new HttpPost(OPENAI_API_URL);
        
        // Set headers
        post.setHeader("Authorization", "Bearer " + apiKey);
        post.setHeader("Content-Type", "application/json");
        
        // Build request body
        JsonObject message = new JsonObject();
        message.addProperty("role", "user");
        
        // Add text and image content
        JsonObject content = new JsonObject();
        content.addProperty("type", "text");
        content.addProperty("text", prompt);
        
        JsonObject imageContent = new JsonObject();
        imageContent.addProperty("type", "image_url");
        JsonObject imageUrl = new JsonObject();
        imageUrl.addProperty("url", "data:image/png;base64," + base64Image);
        imageContent.add("image_url", imageUrl);
        
        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("model", model);
        requestBody.addProperty("max_tokens", 1000);
        // Add messages array with content
        
        post.setEntity(new StringEntity(requestBody.toString(), ContentType.APPLICATION_JSON));
        
        // Execute request
        CloseableHttpResponse response = client.execute(post);
        BufferedReader reader = new BufferedReader(
            new InputStreamReader(response.getEntity().getContent())
        );
        
        StringBuilder result = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            result.append(line);
        }
        
        reader.close();
        client.close();
        
        // Parse response
        JsonObject jsonResponse = gson.fromJson(result.toString(), JsonObject.class);
        return jsonResponse.getAsJsonArray("choices")
            .get(0).getAsJsonObject()
            .get("message").getAsJsonObject()
            .get("content").getAsString();
    }
    
    /**
     * Call OpenAI API (text only)
     */
    private String callOpenAI(String prompt) throws Exception {
        // Similar to above but without image
        // Implement text-only API call
        return ""; // TODO: Implement
    }
    
    // ========================================================================
    // PROMPT BUILDING
    // ========================================================================
    
    private String buildScreenAnalysisPrompt(ScreenContext context) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("You are an expert QA engineer analyzing a web application screen.\n\n");
        prompt.append("TASK: Analyze the provided screenshot and accessibility tree.\n\n");
        
        prompt.append("SCREEN INFORMATION:\n");
        prompt.append("URL: ").append(context.getPageUrl()).append("\n");
        prompt.append("Title: ").append(context.getPageTitle()).append("\n\n");
        
        prompt.append("ACCESSIBILITY TREE:\n");
        prompt.append(context.getAccessibilityTree().toSimplifiedText()).append("\n\n");
        
        prompt.append("ANALYZE AND PROVIDE:\n");
        prompt.append("1. Screen Purpose: Identify the type (login, form, list, detail, error, etc.)\n");
        prompt.append("2. Primary Goal: What should the user accomplish here?\n");
        prompt.append("3. Call-to-Actions: List all interactive elements with importance (1-10)\n");
        prompt.append("4. Navigation Options: Available navigation paths\n");
        prompt.append("5. User Experience: How would a user feel? (guided, confused, stuck, etc.)\n");
        prompt.append("6. Issues: Any usability problems or errors visible?\n\n");
        
        prompt.append("FORMAT: Respond in JSON format:\n");
        prompt.append("{\n");
        prompt.append("  \"screenPurpose\": \"login/form/list/detail/error/content\",\n");
        prompt.append("  \"primaryGoal\": \"description\",\n");
        prompt.append("  \"ctaElements\": [{\"type\": \"button\", \"label\": \"Submit\", \"importance\": 10}],\n");
        prompt.append("  \"navigationOptions\": [\"Home\", \"Back\"],\n");
        prompt.append("  \"userExperience\": \"description\",\n");
        prompt.append("  \"isErrorState\": false,\n");
        prompt.append("  \"isDeadEnd\": false\n");
        prompt.append("}\n");
        
        return prompt.toString();
    }
    
    private String buildActionDecisionPrompt(ScreenContext context,
                                            ScreenUnderstanding understanding,
                                            String goal,
                                            Set<String> visitedScreens) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("You are an AI test automation agent exploring a web application.\n\n");
        
        prompt.append("EXPLORATION GOAL: ").append(goal).append("\n\n");
        
        prompt.append("CURRENT SCREEN:\n");
        prompt.append("Purpose: ").append(understanding.getScreenPurpose()).append("\n");
        prompt.append("URL: ").append(context.getPageUrl()).append("\n");
        prompt.append("User Experience: ").append(understanding.getUserExperience()).append("\n\n");
        
        prompt.append("AVAILABLE ACTIONS:\n");
        for (ActionableElement cta : understanding.getCtaElements()) {
            prompt.append("- ").append(cta.toString()).append("\n");
        }
        prompt.append("\n");
        
        prompt.append("VISITED SCREENS: ").append(visitedScreens.size()).append("\n\n");
        
        prompt.append("DECIDE: What is the next best action to take?\n");
        prompt.append("Consider: Goal alignment, exploration coverage, user flow logic\n\n");
        
        prompt.append("RESPOND IN JSON:\n");
        prompt.append("{\n");
        prompt.append("  \"action\": \"CLICK/TYPE/SELECT/NAVIGATE_BACK/COMPLETE/STUCK\",\n");
        prompt.append("  \"targetLocator\": \"element locator\",\n");
        prompt.append("  \"inputValue\": \"value if typing\",\n");
        prompt.append("  \"reasoning\": \"why this action\"\n");
        prompt.append("}\n");
        
        return prompt.toString();
    }
    
    private String buildUXFeedbackPrompt(ScreenContext context,
                                        ScreenUnderstanding understanding,
                                        FlowNode flowNode) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("As a UX expert, provide human-style feedback on this screen.\n\n");
        
        prompt.append("SCREEN: ").append(understanding.getScreenPurpose()).append("\n");
        prompt.append("URL: ").append(context.getPageUrl()).append("\n");
        prompt.append("Visit Count: ").append(flowNode.getVisitCount()).append("\n");
        prompt.append("User Experience: ").append(understanding.getUserExperience()).append("\n\n");
        
        prompt.append("PROVIDE FEEDBACK:\n");
        prompt.append("1. Type: CONFUSION/TOO_MANY_STEPS/UNCLEAR_CTA/BROKEN_FLOW/POSITIVE/etc.\n");
        prompt.append("2. Severity: 1-10 (10 = critical)\n");
        prompt.append("3. Message: Human-readable description\n");
        prompt.append("4. Suggestions: 2-3 actionable improvements\n\n");
        
        prompt.append("RESPOND IN JSON.\n");
        
        return prompt.toString();
    }
    
    private String buildSummaryPrompt(FlowMap flowMap, List<UXFeedback> feedbackList) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Summarize this exploration session in a human-readable report.\n\n");
        
        prompt.append("STATISTICS:\n");
        prompt.append("- Screens: ").append(flowMap.getTotalNodes()).append("\n");
        prompt.append("- Transitions: ").append(flowMap.getTotalEdges()).append("\n");
        prompt.append("- Broken Paths: ").append(flowMap.getBrokenPaths().size()).append("\n");
        prompt.append("- UX Issues: ").append(feedbackList.size()).append("\n\n");
        
        prompt.append("Create an executive summary highlighting:\n");
        prompt.append("1. Overall application health\n");
        prompt.append("2. Critical issues found\n");
        prompt.append("3. UX strengths and weaknesses\n");
        prompt.append("4. Top 5 recommendations\n");
        
        return prompt.toString();
    }
    
    // ========================================================================
    // RESPONSE PARSING
    // ========================================================================
    
    private ScreenUnderstanding parseScreenUnderstanding(String jsonResponse, ScreenContext context) {
        // TODO: Parse JSON response from OpenAI into ScreenUnderstanding object
        // Use Gson to deserialize
        ScreenUnderstanding understanding = new ScreenUnderstanding();
        // ... parse JSON fields ...
        return understanding;
    }
    
    private ExplorationAction parseExplorationAction(String jsonResponse) {
        // TODO: Parse JSON response into ExplorationAction
        ExplorationAction action = new ExplorationAction(
            ExplorationAction.ActionType.CLICK,
            "placeholder",
            "AI decided action"
        );
        return action;
    }
    
    private UXFeedback parseUXFeedback(String jsonResponse, ScreenContext context, FlowNode flowNode) {
        // TODO: Parse JSON response into UXFeedback
        UXFeedback feedback = new UXFeedback(
            flowNode.getId(),
            context.getPageUrl(),
            UXFeedback.FeedbackType.POSITIVE,
            "AI generated feedback"
        );
        return feedback;
    }
}
