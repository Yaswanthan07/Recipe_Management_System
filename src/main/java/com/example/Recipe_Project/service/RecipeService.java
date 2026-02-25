package com.example.Recipe_Project.service;

import com.example.Recipe_Project.model.Recipe;
import com.example.Recipe_Project.repository.RecipeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RecipeService {
    
    private final RecipeRepository recipeRepository;
    
    // Create
    @Transactional
    public Recipe createRecipe(Recipe recipe) {
        return recipeRepository.save(recipe);
    }
    
    // Read - Get all
    public List<Recipe> getAllRecipes() {
        return recipeRepository.findAll();
    }
    
    // Read - Get by ID
    public Optional<Recipe> getRecipeById(Long id) {
        return recipeRepository.findById(id);
    }
    
    // Update
    @Transactional
    public Recipe updateRecipe(Long id, Recipe recipeDetails) {
        Recipe recipe = recipeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Recipe not found with id: " + id));
        
        recipe.setRecipeId(recipeDetails.getRecipeId());
        recipe.setContient(recipeDetails.getContient());
        recipe.setCountryState(recipeDetails.getCountryState());
        recipe.setCuisine(recipeDetails.getCuisine());
        recipe.setTitle(recipeDetails.getTitle());
        recipe.setUrl(recipeDetails.getUrl());
        recipe.setRating(recipeDetails.getRating());
        recipe.setTotalTime(recipeDetails.getTotalTime());
        recipe.setPrepTime(recipeDetails.getPrepTime());
        recipe.setCookTime(recipeDetails.getCookTime());
        recipe.setDescription(recipeDetails.getDescription());
        recipe.setIngredients(recipeDetails.getIngredients());
        recipe.setInstructions(recipeDetails.getInstructions());
        recipe.setNutrients(recipeDetails.getNutrients());
        recipe.setServes(recipeDetails.getServes());
        
        return recipeRepository.save(recipe);
    }
    
    // Delete
    @Transactional
    public void deleteRecipe(Long id) {
        recipeRepository.deleteById(id);
    }
    
    // Search/Filter operations
    public List<Recipe> findByCuisine(String cuisine) {
        return recipeRepository.findByCuisineContainingIgnoreCase(cuisine);
    }
    
    public List<Recipe> findByTitle(String title) {
        return recipeRepository.findByTitleContainingIgnoreCase(title);
    }
    
    public List<Recipe> findByRating(Double minRating) {
        return recipeRepository.findByRatingGreaterThanEqual(minRating);
    }
    
    public List<Recipe> findByMaxTime(Integer maxTime) {
        return recipeRepository.findByTotalTimeLessThanEqual(maxTime);
    }
    
    public List<Recipe> findByCountryState(String countryState) {
        return recipeRepository.findByCountryStateContainingIgnoreCase(countryState);
    }
    
    public List<Recipe> findByContinent(String continent) {
        return recipeRepository.findByContientContainingIgnoreCase(continent);
    }
    
    public List<Recipe> findByIngredient(String ingredient) {
        return recipeRepository.findByIngredient(ingredient);
    }
    
    public List<Recipe> searchRecipes(String cuisine, Double minRating, Integer maxTime) {
        return recipeRepository.searchRecipes(cuisine, minRating, maxTime);
    }
    
    // Bulk save for JSON import
    @Transactional
    public List<Recipe> saveAll(List<Recipe> recipes) {
        return recipeRepository.saveAll(recipes);
    }
    
    public long count() {
        return recipeRepository.count();
    }
}
