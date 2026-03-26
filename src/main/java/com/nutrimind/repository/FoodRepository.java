package com.nutrimind.repository;

import com.nutrimind.model.Food;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

/**
 * FoodRepository — In-Memory Data Store
 *
 * In a real production app, this would connect to a database (MySQL, PostgreSQL, etc.)
 * For this project, we store data in a HashMap so there's no database setup needed.
 *
 * @Repository tells Spring: "This is a data-access component."
 * Spring will manage it as a singleton bean (one instance shared across the app).
 *
 * AtomicLong: Thread-safe counter to generate unique IDs (1, 2, 3, 4...)
 * HashMap: Key = food ID, Value = Food object
 */
@Repository
public class FoodRepository {

    // Thread-safe ID counter — starts at 1
    private final AtomicLong idCounter = new AtomicLong(1);

    // Our in-memory "database" — maps ID → Food
    private final Map<Long, Food> foodStore = new HashMap<>();

    /**
     * Constructor: Pre-loads some sample food data so the API isn't empty on startup.
     * This lets you test GET /foods immediately without adding data first.
     */
    public FoodRepository() {
        seedData();
    }

    // ─────────────────────────────────────────────
    //  CRUD Operations
    // ─────────────────────────────────────────────

    /**
     * Save a new food item.
     * Assigns a unique ID, then stores it.
     *
     * @param food  Food object without an ID (user-provided)
     * @return      The saved Food object with its assigned ID
     */
    public Food save(Food food) {
        long id = idCounter.getAndIncrement();
        food.setId(id);
        foodStore.put(id, food);
        return food;
    }

    /**
     * Get all food items.
     *
     * @return List of all foods in the store
     */
    public List<Food> findAll() {
        return new ArrayList<>(foodStore.values());
    }

    /**
     * Get a food item by its ID.
     *
     * @param id  The food ID to look up
     * @return    Optional<Food> — present if found, empty if not
     *            Using Optional is better than returning null (avoids NullPointerException)
     */
    public Optional<Food> findById(Long id) {
        return Optional.ofNullable(foodStore.get(id));
    }

    /**
     * Update an existing food item.
     * We check if it exists first, then overwrite it.
     *
     * @param id          The ID of the food to update
     * @param updatedFood The new food data
     * @return            Optional<Food> — present if update succeeded
     */
    public Optional<Food> update(Long id, Food updatedFood) {
        if (!foodStore.containsKey(id)) {
            return Optional.empty();
        }
        updatedFood.setId(id); // Keep the original ID
        foodStore.put(id, updatedFood);
        return Optional.of(updatedFood);
    }

    /**
     * Delete a food item by ID.
     *
     * @param id  The ID to delete
     * @return    true if deleted, false if not found
     */
    public boolean deleteById(Long id) {
        return foodStore.remove(id) != null;
    }

    // ─────────────────────────────────────────────
    //  Seed Data (sample foods on startup)
    // ─────────────────────────────────────────────

    private void seedData() {
        Food rice = new Food(null, "Brown Rice", "Carbs", 216, 5.0, 45.0, 1.8,
                "Slow-release carb, great for sustained energy");
        Food chicken = new Food(null, "Grilled Chicken Breast", "Protein", 165, 31.0, 0.0, 3.6,
                "Lean protein, low in fat");
        Food spinach = new Food(null, "Spinach", "Vegetable", 23, 2.9, 3.6, 0.4,
                "High in iron and vitamins A, C, K");
        Food banana = new Food(null, "Banana", "Fruit", 89, 1.1, 23.0, 0.3,
                "Good pre-workout energy source");
        Food avocado = new Food(null, "Avocado", "Healthy Fat", 160, 2.0, 9.0, 15.0,
                "Rich in healthy monounsaturated fats");

        save(rice);
        save(chicken);
        save(spinach);
        save(banana);
        save(avocado);
    }
}
