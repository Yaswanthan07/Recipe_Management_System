package com.example.Recipe_Project.controller;

import com.example.Recipe_Project.model.Recipe;
import com.example.Recipe_Project.service.RecipeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recipes")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class RecipeController {
    
    private final RecipeService recipeService;
    
    // ============== CRUD Operations ==============
    
    // Create a new recipe
    @PostMapping
    public ResponseEntity<Recipe> createRecipe(@RequestBody Recipe recipe) {
        Recipe savedRecipe = recipeService.createRecipe(recipe);
        return new ResponseEntity<>(savedRecipe, HttpStatus.CREATED);
    }
    
    // Get all recipes
    @GetMapping
    public ResponseEntity<List<Recipe>> getAllRecipes() {
        List<Recipe> recipes = recipeService.getAllRecipes();
        return ResponseEntity.ok(recipes);
    }
    
    // Get recipe by ID
    @GetMapping("/{id}")
    public ResponseEntity<Recipe> getRecipeById(@PathVariable Long id) {
        return recipeService.getRecipeById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    // Update recipe
    @PutMapping("/{id}")
    public ResponseEntity<Recipe> updateRecipe(@PathVariable Long id, @RequestBody Recipe recipeDetails) {
        try {
            Recipe updatedRecipe = recipeService.updateRecipe(id, recipeDetails);
            return ResponseEntity.ok(updatedRecipe);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    // Delete recipe
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRecipe(@PathVariable Long id) {
        recipeService.deleteRecipe(id);
        return ResponseEntity.noContent().build();
    }
    
    // Get total count
    @GetMapping("/count")
    public ResponseEntity<Long> getRecipeCount() {
        return ResponseEntity.ok(recipeService.count());
    }
    
    // ============== Search/Filter Operations ==============
    
    // Search by cuisine
    @GetMapping("/search/cuisine")
    public ResponseEntity<List<Recipe>> searchByCuisine(@RequestParam String cuisine) {
        List<Recipe> recipes = recipeService.findByCuisine(cuisine);
        return ResponseEntity.ok(recipes);
    }
    
    // Search by title
    @GetMapping("/search/title")
    public ResponseEntity<List<Recipe>> searchByTitle(@RequestParam String title) {
        List<Recipe> recipes = recipeService.findByTitle(title);
        return ResponseEntity.ok(recipes);
    }
    
    // Filter by rating (minimum)
    @GetMapping("/filter/rating")
    public ResponseEntity<List<Recipe>> filterByRating(@RequestParam Double minRating) {
        List<Recipe> recipes = recipeService.findByRating(minRating);
        return ResponseEntity.ok(recipes);
    }
    
    // Filter by total time (maximum)
    @GetMapping("/filter/time")
    public ResponseEntity<List<Recipe>> filterByTime(@RequestParam Integer maxTime) {
        List<Recipe> recipes = recipeService.findByMaxTime(maxTime);
        return ResponseEntity.ok(recipes);
    }
    
    // Search by country/state
    @GetMapping("/search/country")
    public ResponseEntity<List<Recipe>> searchByCountry(@RequestParam String country) {
        List<Recipe> recipes = recipeService.findByCountryState(country);
        return ResponseEntity.ok(recipes);
    }
    
    // Search by continent
    @GetMapping("/search/continent")
    public ResponseEntity<List<Recipe>> searchByContinent(@RequestParam String continent) {
        List<Recipe> recipes = recipeService.findByContinent(continent);
        return ResponseEntity.ok(recipes);
    }
    
    // Search by ingredient
    @GetMapping("/search/ingredient")
    public ResponseEntity<List<Recipe>> searchByIngredient(@RequestParam String ingredient) {
        List<Recipe> recipes = recipeService.findByIngredient(ingredient);
        return ResponseEntity.ok(recipes);
    }
    
    // Advanced search with multiple filters
    @GetMapping("/search/advanced")
    public ResponseEntity<List<Recipe>> advancedSearch(
            @RequestParam(required = false) String cuisine,
            @RequestParam(required = false) Double minRating,
            @RequestParam(required = false) Integer maxTime) {
        List<Recipe> recipes = recipeService.searchRecipes(cuisine, minRating, maxTime);
        return ResponseEntity.ok(recipes);
    }
}
