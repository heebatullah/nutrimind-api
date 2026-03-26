package com.nutrimind.service;

import com.nutrimind.model.Food;
import com.nutrimind.model.NutriReport;
import com.nutrimind.repository.FoodRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * FoodService — Business Logic Layer
 *
 * The Service layer sits between the Controller and the Repository.
 * It handles the business logic — things like:
 *   - What happens when a food is added
 *   - How to coordinate CRUD with AI analysis
 *   - Any rules or transformations needed
 *
 * This separation (Controller → Service → Repository) is called
 * "Layered Architecture" and is standard in Spring Boot apps.
 *
 * @Service marks this as a Spring-managed service bean.
 */
@Service
public class FoodService {

    // Spring will auto-inject (autowire) these via the constructor
    private final FoodRepository foodRepository;
    private final GeminiService geminiService;

    // Constructor Injection — the Spring recommended approach
    public FoodService(FoodRepository foodRepository, GeminiService geminiService) {
        this.foodRepository = foodRepository;
        this.geminiService = geminiService;
    }

    // ─────────────────────────────────────────────
    //  CRUD Operations
    // ─────────────────────────────────────────────

    /**
     * Add a new food item.
     *
     * @param food  Food data from the request body
     * @return      The saved food with its assigned ID
     */
    public Food addFood(Food food) {
        return foodRepository.save(food);
    }

    /**
     * Get all food items.
     *
     * @return List of all foods
     */
    public List<Food> getAllFoods() {
        return foodRepository.findAll();
    }

    /**
     * Get a food by ID.
     *
     * @param id  The food ID
     * @return    Optional<Food> — present if found
     */
    public Optional<Food> getFoodById(Long id) {
        return foodRepository.findById(id);
    }

    /**
     * Update a food item.
     *
     * @param id          ID of the food to update
     * @param updatedFood New food data
     * @return            Optional<Food> — present if update succeeded
     */
    public Optional<Food> updateFood(Long id, Food updatedFood) {
        return foodRepository.update(id, updatedFood);
    }

    /**
     * Delete a food item.
     *
     * @param id  ID of the food to delete
     * @return    true if deleted, false if not found
     */
    public boolean deleteFood(Long id) {
        return foodRepository.deleteById(id);
    }

    // ─────────────────────────────────────────────
    //  AI Analysis
    // ─────────────────────────────────────────────

    /**
     * ⭐ STAR FEATURE: Analyze a list of foods using AI
     *
     * This calls GeminiService to get an AI-powered NutriReport
     * for the given list of food IDs.
     *
     * @param foodIds  List of food IDs to analyze
     * @return         NutriReport with AI insights
     * @throws Exception if foods not found or AI call fails
     */
    public NutriReport analyzeMeal(List<Long> foodIds) throws Exception {
        // Look up each food by ID — throw an error if any ID doesn't exist
        List<Food> foods = foodIds.stream()
                .map(id -> foodRepository.findById(id)
                        .orElseThrow(() -> new RuntimeException("Food not found with id: " + id)))
                .toList();

        if (foods.isEmpty()) {
            throw new IllegalArgumentException("No foods provided for analysis");
        }

        // Delegate to GeminiService for the actual AI call
        return geminiService.analyzeMeal(foods);
    }
}
