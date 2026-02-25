package com.example.Recipe_Project.util;

import com.example.Recipe_Project.model.Nutrients;
import com.example.Recipe_Project.model.Recipe;
import com.example.Recipe_Project.service.RecipeService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class JsonDataLoader implements CommandLineRunner {
    
    private final RecipeService recipeService;
    private final ObjectMapper objectMapper;
    
    @Override
    public void run(String... args) throws Exception {
        // Check if data already exists
        if (recipeService.count() > 0) {
            log.info("Database already contains {} recipes. Skipping data load.", recipeService.count());
            return;
        }
        
        log.info("Starting to load recipes from JSON file...");
        
        try {
            // Load JSON file
            File jsonFile = new File("US_recipes_null (1).json");
            
            if (!jsonFile.exists()) {
                log.error("JSON file not found: {}", jsonFile.getAbsolutePath());
                return;
            }
            
            // Parse JSON as a Map
            Map<String, JsonNode> recipesMap = objectMapper.readValue(jsonFile, 
                    new TypeReference<Map<String, JsonNode>>() {});
            
            log.info("Found {} recipes in JSON file", recipesMap.size());
            
            List<Recipe> recipes = new ArrayList<>();
            int count = 0;
            int batchSize = 100;
            
            for (Map.Entry<String, JsonNode> entry : recipesMap.entrySet()) {
                try {
                    String recipeId = entry.getKey();
                    JsonNode recipeNode = entry.getValue();
                    
                    Recipe recipe = new Recipe();
                    recipe.setRecipeId(recipeId);
                    recipe.setContient(getTextValue(recipeNode, "Contient"));
                    recipe.setCountryState(getTextValue(recipeNode, "Country_State"));
                    recipe.setCuisine(getTextValue(recipeNode, "cuisine"));
                    recipe.setTitle(getTextValue(recipeNode, "title"));
                    recipe.setUrl(getTextValue(recipeNode, "URL"));
                    
                    // Handle rating
                    if (recipeNode.has("rating") && !recipeNode.get("rating").isNull()) {
                        recipe.setRating(recipeNode.get("rating").asDouble());
                    }
                    
                    // Handle times
                    if (recipeNode.has("total_time") && !recipeNode.get("total_time").isNull()) {
                        recipe.setTotalTime(recipeNode.get("total_time").asInt());
                    }
                    if (recipeNode.has("prep_time") && !recipeNode.get("prep_time").isNull()) {
                        recipe.setPrepTime(recipeNode.get("prep_time").asInt());
                    }
                    if (recipeNode.has("cook_time") && !recipeNode.get("cook_time").isNull()) {
                        recipe.setCookTime(recipeNode.get("cook_time").asInt());
                    }
                    
                    recipe.setDescription(getTextValue(recipeNode, "description"));
                    
                    // Handle ingredients
                    if (recipeNode.has("ingredients") && recipeNode.get("ingredients").isArray()) {
                        List<String> ingredients = new ArrayList<>();
                        recipeNode.get("ingredients").forEach(node -> ingredients.add(node.asText()));
                        recipe.setIngredients(ingredients);
                    }
                    
                    // Handle instructions
                    if (recipeNode.has("instructions") && recipeNode.get("instructions").isArray()) {
                        List<String> instructions = new ArrayList<>();
                        recipeNode.get("instructions").forEach(node -> instructions.add(node.asText()));
                        recipe.setInstructions(instructions);
                    }
                    
                    // Handle nutrients
                    if (recipeNode.has("nutrients") && !recipeNode.get("nutrients").isNull()) {
                        JsonNode nutrientsNode = recipeNode.get("nutrients");
                        Nutrients nutrients = new Nutrients();
                        nutrients.setCalories(getTextValue(nutrientsNode, "calories"));
                        nutrients.setCarbohydrateContent(getTextValue(nutrientsNode, "carbohydrateContent"));
                        nutrients.setCholesterolContent(getTextValue(nutrientsNode, "cholesterolContent"));
                        nutrients.setFiberContent(getTextValue(nutrientsNode, "fiberContent"));
                        nutrients.setProteinContent(getTextValue(nutrientsNode, "proteinContent"));
                        nutrients.setSaturatedFatContent(getTextValue(nutrientsNode, "saturatedFatContent"));
                        nutrients.setSodiumContent(getTextValue(nutrientsNode, "sodiumContent"));
                        nutrients.setSugarContent(getTextValue(nutrientsNode, "sugarContent"));
                        nutrients.setFatContent(getTextValue(nutrientsNode, "fatContent"));
                        nutrients.setUnsaturatedFatContent(getTextValue(nutrientsNode, "unsaturatedFatContent"));
                        recipe.setNutrients(nutrients);
                    }
                    
                    recipe.setServes(getTextValue(recipeNode, "serves"));
                    
                    recipes.add(recipe);
                    count++;
                    
                    // Save in batches
                    if (recipes.size() >= batchSize) {
                        recipeService.saveAll(recipes);
                        log.info("Saved batch of {} recipes. Total processed: {}", recipes.size(), count);
                        recipes.clear();
                    }
                    
                } catch (Exception e) {
                    log.error("Error processing recipe {}: {}", entry.getKey(), e.getMessage());
                }
            }
            
            // Save remaining recipes
            if (!recipes.isEmpty()) {
                recipeService.saveAll(recipes);
                log.info("Saved final batch of {} recipes", recipes.size());
            }
            
            log.info("Successfully loaded {} recipes into database", count);
            
        } catch (Exception e) {
            log.error("Error loading recipes from JSON: {}", e.getMessage(), e);
        }
    }
    
    private String getTextValue(JsonNode node, String fieldName) {
        if (node.has(fieldName) && !node.get(fieldName).isNull()) {
            return node.get(fieldName).asText();
        }
        return null;
    }
}
