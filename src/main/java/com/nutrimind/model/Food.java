package com.nutrimind.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Food Model
 *
 * This is our data model — it represents what a "Food" looks like in our system.
 * Lombok annotations (@Data, @NoArgsConstructor, @AllArgsConstructor) auto-generate:
 *   - Getters and Setters for all fields
 *   - toString(), equals(), hashCode()
 *   - A no-argument constructor
 *   - An all-argument constructor
 *
 * Without Lombok you'd write ~50 lines of boilerplate. With Lombok: just annotations.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Food {

    /**
     * Unique ID — auto-assigned by our FoodRepository.
     * Users don't send this; the system generates it.
     */
    private Long id;

    /**
     * Name of the food item. e.g. "Brown Rice", "Grilled Chicken"
     * @NotBlank ensures the field can't be empty or null.
     */
    @NotBlank(message = "Food name cannot be blank")
    private String name;

    /**
     * Food category. e.g. "Protein", "Carbs", "Vegetable", "Fruit"
     */
    @NotBlank(message = "Category cannot be blank")
    private String category;

    /**
     * Calories per 100g serving.
     * @NotNull ensures it's present. @Min(0) ensures it's not negative.
     */
    @NotNull(message = "Calories cannot be null")
    @Min(value = 0, message = "Calories must be 0 or more")
    private Integer caloriesPer100g;

    /**
     * Protein content in grams per 100g serving.
     */
    @NotNull(message = "Protein cannot be null")
    @Min(value = 0, message = "Protein must be 0 or more")
    private Double proteinGrams;

    /**
     * Carbohydrate content in grams per 100g serving.
     */
    @NotNull(message = "Carbs cannot be null")
    @Min(value = 0, message = "Carbs must be 0 or more")
    private Double carbsGrams;

    /**
     * Fat content in grams per 100g serving.
     */
    @NotNull(message = "Fat cannot be null")
    @Min(value = 0, message = "Fat must be 0 or more")
    private Double fatGrams;

    /**
     * Optional notes about the food.
     * e.g. "High in iron", "Good pre-workout carb"
     */
    private String notes;
}
