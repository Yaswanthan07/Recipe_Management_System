# Frontend Setup Guide - Recipe Management System

## What's Included

I've created a complete frontend with:
- **index.html** - Main interface
- **styles.css** - Beautiful styling
- **script.js** - API integration logic

## How to Use

### 1. **Start Your Spring Boot Application**

Make sure your Spring Boot server is running on `http://localhost:8080`:

```bash
# From project root
mvn spring-boot:run
```

### 2. **Access the Frontend**

Once the server is running, open your browser and go to:

```
http://localhost:8080
```

The frontend will automatically load!

## Features

### Recipe Display
- ✅ View all recipes in a beautiful grid layout
- ✅ See key information at a glance (rating, time, cuisine)
- ✅ Click "View Details" for complete recipe information

### Search
- 🔍 Search recipes by title
- 🏷️ Filter by cuisine type
- ⭐ Filter by minimum rating
- ⏱️ Filter by maximum cooking time

### Recipe Management
- 📋 View detailed recipe information
- 🗑️ Delete recipes with confirmation
- 🎨 Beautiful modal popup for details

## How It Works

### Frontend Architecture

```
┌─────────────────────────────────────────┐
│         Browser (Frontend)              │
│  ┌─────────────────────────────────────┐│
│  │ index.html (UI)                     ││
│  │ styles.css (Design)                 ││
│  │ script.js (Logic & API calls)       ││
│  └─────────────────────────────────────┘│
└────────────────┬────────────────────────┘
                 │
        HTTP/REST Requests
                 │
                 ▼
┌─────────────────────────────────────────┐
│    Spring Boot Backend (Port 8080)      │
│  ┌─────────────────────────────────────┐│
│  │ RecipeController                    ││
│  │ RecipeService                       ││
│  │ RecipeRepository                    ││
│  │ MySQL Database                      ││
│  └─────────────────────────────────────┘│
└─────────────────────────────────────────┘
```

### API Connection Flow

```javascript
// Example: Frontend fetches all recipes
GET http://localhost:8080/api/recipes

// Backend responds with
[
  {
    "id": 1,
    "title": "Pasta Carbonara",
    "cuisine": "Italian",
    "rating": 4.5,
    "totalTime": 30,
    ...
  }
]

// Frontend renders in grid
```

## Key API Endpoints Used

| Operation | Endpoint | Method |
|-----------|----------|--------|
| Get All Recipes | `/api/recipes` | GET |
| Get Recipe Details | `/api/recipes/{id}` | GET |
| Search by Title | `/api/recipes/search/title?title=...` | GET |
| Filter by Cuisine | `/api/recipes/search/cuisine?cuisine=...` | GET |
| Filter by Rating | `/api/recipes/filter/rating?minRating=...` | GET |
| Filter by Time | `/api/recipes/filter/time?maxTime=...` | GET |
| Delete Recipe | `/api/recipes/{id}` | DELETE |

## Configuration Details

### Base URL
The frontend uses `http://localhost:8080/api/recipes` as the API base URL. Change this in `script.js` if needed:

```javascript
// Line 4 in script.js
const API_BASE_URL = 'http://localhost:8080/api/recipes';
```

### CORS is Already Enabled
Your Spring Boot app has CORS enabled in `RecipeController.java`:

```java
@CrossOrigin(origins = "*")
public class RecipeController {
```

This means the frontend can make requests from any origin without CORS issues.

## File Locations

```
src/main/resources/static/
├── index.html      (Main HTML page)
├── styles.css      (Styling)
└── script.js       (JavaScript logic)
```

These files are automatically served by Spring Boot from the `/static` directory.

## Troubleshooting

### Issue: "Failed to load recipes. Please check if the server is running."

**Solution:**
1. Make sure Spring Boot is running: `mvn spring-boot:run`
2. Check that MySQL database is running and populated
3. Verify the database URL in `application.properties`
4. Check browser console (F12 → Console) for more details

### Issue: CORS errors

**Solution:**
- The backend already has CORS configured, so this shouldn't happen
- If it does, verify that Spring Boot has `@CrossOrigin(origins = "*")`

### Issue: API returns 500 error

**Solution:**
1. Check Spring Boot console for error messages
2. Verify MySQL database connection
3. Check that data is properly loaded in the database

## How to Customize

### Change Base API URL
Edit `script.js` line 4:
```javascript
const API_BASE_URL = 'http://your-server:8080/api/recipes';
```

### Change Colors/Theme
Edit `styles.css`:
- Primary color: `#667eea` (purple)
- Secondary color: `#764ba2` (darker purple)
- Find and replace with your colors

### Add More Features
All API calls are in `script.js`. Add new functions to:
- Filter by ingredients
- Sort results
- Create/update recipes
- Add recipe ratings

## Browser Support

Works on:
- ✅ Chrome/Chromium 90+
- ✅ Firefox 88+
- ✅ Safari 14+
- ✅ Edge 90+

## Performance Tips

1. **First Load**: May take a few seconds if loading many recipes
2. **Search**: Searches are done server-side (more efficient)
3. **Filters**: Applied in combination (client-side filtering for rating/time)

## Next Steps

1. ✅ Start Spring Boot: `mvn spring-boot:run`
2. ✅ Open: `http://localhost:8080`
3. ✅ Search and explore recipes!
4. ✅ Customize colors in `styles.css`
5. ✅ Add more features as needed

## Need Help?

- Check browser console (F12) for JavaScript errors
- Check Spring Boot console for backend errors
- Verify MySQL is running and has data
- Make sure port 8080 is not blocked by firewall

---

**Happy Cooking! 🍳**
