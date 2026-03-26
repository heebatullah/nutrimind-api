package com.nutrimind.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * NutriReport — The AI-generated response model
 *
 * When a user POSTs to /foods/analyze, this is the object we send back.
 * It wraps everything the AI tells us into a clean, structured JSON response.
 *
 * Example JSON output:
 * {
 *   "meal": "Brown Rice, Grilled Chicken, Spinach",
 *   "totalCalories": 450,
 *   "totalProtein": 42.0,
 *   "totalCarbs": 55.0,
 *   "totalFat": 8.5,
 *   "aiInsight": "This is a well-balanced meal with high protein...",
 *   "suggestion": "Consider adding avocado for healthy fats",
 *   "healthScore": "8/10"
 * }
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NutriReport {

    /** Comma-separated list of food names analyzed */
    private String meal;

    /** Sum of all calories in the meal */
    private Integer totalCalories;

    /** Sum of all protein in the meal (grams) */
    private Double totalProtein;

    /** Sum of all carbs in the meal (grams) */
    private Double totalCarbs;

    /** Sum of all fat in the meal (grams) */
    private Double totalFat;

    /** AI-generated nutrition insight paragraph */
    private String aiInsight;

    /** AI-generated improvement suggestion */
    private String suggestion;

    /** AI-generated health score out of 10 */
    private String healthScore;
}
