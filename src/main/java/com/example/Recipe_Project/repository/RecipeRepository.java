package com.example.Recipe_Project.repository;

import com.example.Recipe_Project.model.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecipeRepository extends JpaRepository<Recipe, Long> {
    
    // Find by cuisine
    List<Recipe> findByCuisineContainingIgnoreCase(String cuisine);
    
    // Find by title
    List<Recipe> findByTitleContainingIgnoreCase(String title);
    
    // Find by rating greater than or equal
    List<Recipe> findByRatingGreaterThanEqual(Double rating);
    
    // Find by total time less than or equal
    List<Recipe> findByTotalTimeLessThanEqual(Integer totalTime);
    
    // Find by country/state
    List<Recipe> findByCountryStateContainingIgnoreCase(String countryState);
    
    // Find by continent
    List<Recipe> findByContientContainingIgnoreCase(String contient);
    
    // Custom query to search ingredients
    @Query("SELECT r FROM Recipe r JOIN r.ingredients i WHERE LOWER(i) LIKE LOWER(CONCAT('%', :ingredient, '%'))")
    List<Recipe> findByIngredient(@Param("ingredient") String ingredient);
    
    // Find by multiple criteria
    @Query("SELECT r FROM Recipe r WHERE " +
           "(:cuisine IS NULL OR LOWER(r.cuisine) LIKE LOWER(CONCAT('%', :cuisine, '%'))) AND " +
           "(:minRating IS NULL OR r.rating >= :minRating) AND " +
           "(:maxTime IS NULL OR r.totalTime <= :maxTime)")
    List<Recipe> searchRecipes(@Param("cuisine") String cuisine, 
                                @Param("minRating") Double minRating, 
                                @Param("maxTime") Integer maxTime);
}
