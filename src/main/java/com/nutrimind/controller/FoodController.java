package com.nutrimind.controller;

import com.nutrimind.model.Food;
import com.nutrimind.model.NutriReport;
import com.nutrimind.service.FoodService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * FoodController — REST API Endpoints
 *
 * ┌─────────────────────────────────────────────────────────────────┐
 *  API ENDPOINTS SUMMARY
 *  GET    /foods              → Get all foods
 *  POST   /foods              → Add a new food
 *  POST   /foods/analyze      → AI nutrition analysis  ← BEFORE /{id}
 *  GET    /foods/{id}         → Get one food by ID
 *  PUT    /foods/{id}         → Update a food
 *  DELETE /foods/{id}         → Delete a food
 * └─────────────────────────────────────────────────────────────────┘
 */
@RestController
@RequestMapping("/foods")
@CrossOrigin(origins = "*")
public class FoodController {

    private final FoodService foodService;

    public FoodController(FoodService foodService) {
        this.foodService = foodService;
    }

    // ─────────────────────────────────────────────────────────────────
    //  Inner class for the /analyze request body
    //
    //  WHY: When Jackson reads JSON like { "foodIds": [1, 2, 3] } into
    //  a raw Map<String, List<Long>>, it deserializes numbers as Integer
    //  by default, then crashes when we try to use them as Long.
    //
    //  FIX: A dedicated class with List<Long> tells Jackson exactly what
    //  type to use — no cast needed, no crash.
    // ─────────────────────────────────────────────────────────────────
    static class AnalyzeRequest {
        public List<Long> foodIds;
    }

    // ─────────────────────────────────────────────
    //  GET /foods
    // ─────────────────────────────────────────────
    @GetMapping
    public ResponseEntity<List<Food>> getAllFoods() {
        return ResponseEntity.ok(foodService.getAllFoods());
    }

    // ─────────────────────────────────────────────
    //  POST /foods
    // ─────────────────────────────────────────────
    /**
     * In Postman:
     *   Method:  POST
     *   URL:     http://localhost:8080/foods
     *   Headers: Content-Type = application/json
     *   Body → raw → JSON:
     *   {
     *     "name": "Oats",
     *     "category": "Carbs",
     *     "caloriesPer100g": 389,
     *     "proteinGrams": 17.0,
     *     "carbsGrams": 66.0,
     *     "fatGrams": 7.0,
     *     "notes": "Great breakfast option"
     *   }
     */
    @PostMapping
    public ResponseEntity<Food> addFood(@Valid @RequestBody Food food) {
        return ResponseEntity.status(HttpStatus.CREATED).body(foodService.addFood(food));
    }

    // ─────────────────────────────────────────────
    //  POST /foods/analyze  ⭐ AI ENDPOINT
    //  ⚠️ MUST stay above /{id} in the file
    // ─────────────────────────────────────────────
    /**
     * In Postman:
     *   Method:  POST
     *   URL:     http://localhost:8080/foods/analyze
     *   Headers: Content-Type = application/json
     *   Body → raw → JSON:
     *   { "foodIds": [1, 2, 3] }
     */
    @PostMapping("/analyze")
    public ResponseEntity<?> analyzeMeal(@RequestBody AnalyzeRequest request) {
        try {
            if (request.foodIds == null || request.foodIds.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Please provide at least one food ID in 'foodIds'"));
            }
            NutriReport report = foodService.analyzeMeal(request.foodIds);
            return ResponseEntity.ok(report);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "AI analysis failed: " + e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────
    //  GET /foods/{id}
    // ─────────────────────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<?> getFoodById(@PathVariable Long id) {
        return foodService.getFoodById(id)
                .map(food -> ResponseEntity.ok((Object) food))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Food not found with id: " + id)));
    }

    // ─────────────────────────────────────────────
    //  PUT /foods/{id}
    // ─────────────────────────────────────────────
    @PutMapping("/{id}")
    public ResponseEntity<?> updateFood(@PathVariable Long id, @Valid @RequestBody Food food) {
        return foodService.updateFood(id, food)
                .map(updated -> ResponseEntity.ok((Object) updated))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Food not found with id: " + id)));
    }

    // ─────────────────────────────────────────────
    //  DELETE /foods/{id}
    // ─────────────────────────────────────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteFood(@PathVariable Long id) {
        boolean deleted = foodService.deleteFood(id);
        if (deleted) {
            return ResponseEntity.ok(Map.of("message", "Food with id " + id + " deleted successfully"));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Food not found with id: " + id));
    }
}