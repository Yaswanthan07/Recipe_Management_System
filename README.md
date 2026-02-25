# Recipe Management System - Spring Boot

## Overview
A RESTful API application built with Spring Boot that manages recipes from US_recipes_null(1).json file with MySQL database persistence.

## Features
1. **Load JSON into MySQL Database** - Automatic data loading on startup
2. **CRUD Operations** - Create, Read, Update, Delete recipes
3. **Search & Filter APIs** - Multiple search and filter endpoints

## Prerequisites
- Java 17 or higher
- MySQL 8.0 or higher
- Maven 3.6+

## Setup Instructions

### 1. Configure MySQL Database
Create a database named `recipe_db`:
```sql
CREATE DATABASE recipe_db;
```

Your current configuration in `application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/recipe_db
spring.datasource.username=Projects
spring.datasource.password=Yaswanthan@97
```

### 2. Place JSON File
Ensure `US_recipes_null (1).json` is in the project root directory (same level as pom.xml)

### 3. Build & Run
```bash
mvn clean install
mvn spring-boot:run
```

The application will:
- Start on port 8080
- Create database tables automatically
- Load JSON data into MySQL (if database is empty)

## API Endpoints

### Base URL
```
http://localhost:8080/api/recipes
```

### CRUD Operations

#### 1. Get All Recipes
```
GET /api/recipes
```

#### 2. Get Recipe by ID
```
GET /api/recipes/{id}
```

#### 3. Create New Recipe
```
POST /api/recipes
Content-Type: application/json

{
  "contient": "North America",
  "countryState": "US",
  "cuisine": "Italian",
  "title": "Pasta Carbonara",
  "rating": 4.5,
  "totalTime": 30,
  "prepTime": 10,
  "cookTime": 20,
  "description": "Classic Italian pasta dish",
  "ingredients": ["pasta", "eggs", "bacon", "parmesan"],
  "instructions": ["Cook pasta", "Fry bacon", "Mix with eggs"],
  "serves": "4 servings"
}
```

#### 4. Update Recipe
```
PUT /api/recipes/{id}
Content-Type: application/json

{
  // Updated recipe data
}
```

#### 5. Delete Recipe
```
DELETE /api/recipes/{id}
```

#### 6. Get Recipe Count
```
GET /api/recipes/count
```

### Search & Filter Operations

#### 1. Search by Cuisine
```
GET /api/recipes/search/cuisine?cuisine=Italian
```

#### 2. Search by Title
```
GET /api/recipes/search/title?title=Pasta
```

#### 3. Search by Ingredient
```
GET /api/recipes/search/ingredient?ingredient=chicken
```

#### 4. Search by Country
```
GET /api/recipes/search/country?country=US
```

#### 5. Search by Continent
```
GET /api/recipes/search/continent?continent=North America
```

#### 6. Filter by Minimum Rating
```
GET /api/recipes/filter/rating?minRating=4.5
```

#### 7. Filter by Maximum Time
```
GET /api/recipes/filter/time?maxTime=30
```

#### 8. Advanced Search (Multiple Filters)
```
GET /api/recipes/search/advanced?cuisine=Italian&minRating=4.0&maxTime=45
```

## Testing with cURL

### Example: Get all recipes
```bash
curl http://localhost:8080/api/recipes
```

### Example: Search by cuisine
```bash
curl "http://localhost:8080/api/recipes/search/cuisine?cuisine=Italian"
```

### Example: Filter by rating
```bash
curl "http://localhost:8080/api/recipes/filter/rating?minRating=4.5"
```

### Example: Create a recipe
```bash
curl -X POST http://localhost:8080/api/recipes \
  -H "Content-Type: application/json" \
  -d '{
    "contient": "Europe",
    "countryState": "IT",
    "cuisine": "Italian",
    "title": "Margherita Pizza",
    "rating": 4.8,
    "totalTime": 25,
    "ingredients": ["dough", "tomato", "mozzarella", "basil"],
    "instructions": ["Prepare dough", "Add toppings", "Bake"],
    "serves": "2 servings"
  }'
```

## Testing with Postman

1. Import collection or create requests manually
2. Set base URL: `http://localhost:8080/api/recipes`
3. Test each endpoint with appropriate HTTP methods

## Database Schema

### Tables Created
- `recipes` - Main recipe table
- `recipe_ingredients` - Recipe ingredients (one-to-many)
- `recipe_instructions` - Recipe instructions (one-to-many)

## Project Structure
```
src/main/java/com/example/Recipe_Project/
├── config/
│   └── AppConfig.java
├── controller/
│   └── RecipeController.java
├── model/
│   ├── Recipe.java
│   └── Nutrients.java
├── repository/
│   └── RecipeRepository.java
├── service/
│   └── RecipeService.java
└── util/
    └── JsonDataLoader.java
```

## Technologies Used
- Spring Boot 4.0.3
- Spring Data JPA
- MySQL 8
- Lombok
- Jackson (JSON processing)
- Maven

## Notes
- Data loading happens only once (checks if data exists)
- All search operations are case-insensitive
- Ingredients and instructions are stored in separate tables
- Nutrients are embedded within the recipe entity

## Troubleshooting

### Issue: JSON not loading
- Ensure `US_recipes_null (1).json` is in the root directory
- Check file permissions
- Review application logs

### Issue: Database connection error
- Verify MySQL is running
- Check credentials in `application.properties`
- Ensure `recipe_db` database exists

### Issue: Port 8080 already in use
Add to `application.properties`:
```properties
server.port=8081
```
