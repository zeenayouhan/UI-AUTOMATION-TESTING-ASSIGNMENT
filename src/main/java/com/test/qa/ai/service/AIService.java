package com.test.qa.ai.service;

import com.test.qa.ai.models.*;

/**
 * Interface for AI-powered screen understanding and exploration
 * Supports pluggable AI providers (OpenAI, Claude, Gemini, etc.)
 */
public interface AIService {
    
    /**
     * Analyze the current screen and understand its purpose
     * @param context The current screen context with screenshot and accessibility tree
     * @return Understanding of the screen purpose, CTAs, and navigation
     */
    ScreenUnderstanding analyzeScreen(ScreenContext context);
    
    /**
     * Decide the next action to take based on screen understanding and exploration goal
     * @param context Current screen context
     * @param understanding Current screen understanding
     * @param goal Exploration goal (optional)
     * @param visitedScreens List of previously visited screen IDs to avoid loops
     * @return The next action to take
     */
    ExplorationAction decideNextAction(ScreenContext context, 
                                      ScreenUnderstanding understanding, 
                                      String goal,
                                      java.util.Set<String> visitedScreens);
    
    /**
     * Generate human-style UX feedback based on exploration
     * @param context Current screen context
     * @param understanding Screen understanding
     * @param flowNode The flow node for this screen
     * @return UX feedback with human-readable insights
     */
    UXFeedback generateUXFeedback(ScreenContext context, 
                                 ScreenUnderstanding understanding,
                                 FlowNode flowNode);
    
    /**
     * Detect if the current screen indicates being stuck or in an error state
     * @param context Current screen context
     * @param understanding Screen understanding
     * @return True if stuck/error state detected
     */
    boolean isStuckOrErrorState(ScreenContext context, ScreenUnderstanding understanding);
    
    /**
     * Generate a summary of the exploration session
     * @param flowMap The complete flow map
     * @param feedbackList All UX feedback collected
     * @return Human-readable summary
     */
    String generateExplorationSummary(FlowMap flowMap, java.util.List<UXFeedback> feedbackList);
}
