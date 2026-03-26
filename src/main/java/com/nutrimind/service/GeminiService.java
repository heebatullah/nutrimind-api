package com.nutrimind.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nutrimind.model.Food;
import com.nutrimind.model.NutriReport;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * GeminiService — AI Integration Layer
 *
 * This service calls Google Gemini's API to analyze a list of foods
 * and return intelligent nutrition insights.
 *
 * @Service tells Spring: "This is a business logic component."
 * @Value injects the API key from application.properties at runtime.
 *
 * Flow:
 *   1. Receive a list of Food objects
 *   2. Calculate totals (calories, protein, carbs, fat)
 *   3. Build a prompt describing the meal
 *   4. Send prompt to Gemini API
 *   5. Parse the AI response into a NutriReport
 *   6. Return the NutriReport
 */
@Service
public class GeminiService {

    // Injected from application.properties: gemini.api.key=YOUR_KEY_HERE
    @Value("${gemini.api.key}")
    private String apiKey;

    // Gemini 2.0 Flash endpoint (free tier — replaces retired 1.5)
    private static final String GEMINI_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent";

    private final OkHttpClient httpClient = new OkHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Analyze a list of foods and return an AI-powered NutriReport.
     *
     * @param foods  List of Food objects to analyze
     * @return       NutriReport with calculated totals + AI insights
     * @throws Exception if the API call fails
     */
    public NutriReport analyzeMeal(List<Food> foods) throws Exception {

        // ── Step 1: Calculate meal totals ───────────────────────────
        String mealNames = foods.stream()
                .map(Food::getName)
                .collect(Collectors.joining(", "));

        int totalCalories = foods.stream()
                .mapToInt(Food::getCaloriesPer100g)
                .sum();

        double totalProtein = foods.stream()
                .mapToDouble(Food::getProteinGrams)
                .sum();

        double totalCarbs = foods.stream()
                .mapToDouble(Food::getCarbsGrams)
                .sum();

        double totalFat = foods.stream()
                .mapToDouble(Food::getFatGrams)
                .sum();

        // ── Step 2: Build the prompt ─────────────────────────────────
        String prompt = buildPrompt(mealNames, totalCalories, totalProtein, totalCarbs, totalFat);

        // ── Step 3: Call Gemini API ──────────────────────────────────
        String aiResponseText = callGeminiApi(prompt);

        // ── Step 4: Parse AI response ────────────────────────────────
        String[] parsed = parseAiResponse(aiResponseText);

        // ── Step 5: Build and return NutriReport ─────────────────────
        return new NutriReport(
                mealNames,
                totalCalories,
                totalProtein,
                totalCarbs,
                totalFat,
                parsed[0], // aiInsight
                parsed[1], // suggestion
                parsed[2]  // healthScore
        );
    }

    // ─────────────────────────────────────────────────────────────────
    //  Helper: Build the AI prompt
    // ─────────────────────────────────────────────────────────────────

    private String buildPrompt(String meal, int calories, double protein, double carbs, double fat) {
        return String.format("""
                You are a professional nutritionist AI assistant.
                
                Analyze this meal and provide a brief nutrition assessment:
                
                Meal: %s
                Total Calories: %d kcal
                Total Protein: %.1fg
                Total Carbohydrates: %.1fg
                Total Fat: %.1fg
                
                Respond in EXACTLY this format (no extra text, no markdown):
                INSIGHT: [2-3 sentence nutrition insight about this meal]
                SUGGESTION: [1 specific actionable improvement suggestion]
                SCORE: [a score like 7/10 with one sentence reason]
                """,
                meal, calories, protein, carbs, fat);
    }

    // ─────────────────────────────────────────────────────────────────
    //  Helper: Call Gemini REST API
    // ─────────────────────────────────────────────────────────────────

    private String callGeminiApi(String prompt) throws Exception {
        // Build the JSON request body that Gemini expects
        String requestBody = String.format("""
                {
                  "contents": [{
                    "parts": [{
                      "text": "%s"
                    }]
                  }]
                }
                """, prompt.replace("\"", "\\\"").replace("\n", "\\n"));

        // Build HTTP POST request
        Request request = new Request.Builder()
                .url(GEMINI_URL + "?key=" + apiKey)
                .post(RequestBody.create(requestBody, MediaType.parse("application/json")))
                .build();

        // Execute the request
        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new RuntimeException("Gemini API error: " + response.code()
                        + " - " + response.body().string());
            }

            // Parse the JSON response to extract the text
            String responseJson = response.body().string();
            JsonNode root = objectMapper.readTree(responseJson);

            // Navigate the nested JSON: candidates[0].content.parts[0].text
            return root.path("candidates")
                    .path(0)
                    .path("content")
                    .path("parts")
                    .path(0)
                    .path("text")
                    .asText("No response from AI");
        }
    }

    // ─────────────────────────────────────────────────────────────────
    //  Helper: Parse AI response into insight, suggestion, score
    // ─────────────────────────────────────────────────────────────────

    private String[] parseAiResponse(String aiText) {
        String insight = "Could not parse AI insight.";
        String suggestion = "No suggestion available.";
        String score = "N/A";

        // Split the response line by line and extract each section
        for (String line : aiText.split("\n")) {
            line = line.trim();
            if (line.startsWith("INSIGHT:")) {
                insight = line.substring("INSIGHT:".length()).trim();
            } else if (line.startsWith("SUGGESTION:")) {
                suggestion = line.substring("SUGGESTION:".length()).trim();
            } else if (line.startsWith("SCORE:")) {
                score = line.substring("SCORE:".length()).trim();
            }
        }

        return new String[]{insight, suggestion, score};
    }
}