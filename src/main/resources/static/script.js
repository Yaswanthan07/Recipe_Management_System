// Base API URL
const API_BASE_URL = 'http://localhost:8080/api/recipes';

// State management
const state = {
    isLoading: false,
    requestInProgress: false,
    lastSearchTime: 0,
    debounceDelay: 500
};

// DOM Elements
const searchInput = document.getElementById('searchInput');
const cuisineFilter = document.getElementById('cuisineFilter');
const ratingFilter = document.getElementById('ratingFilter');
const timeFilter = document.getElementById('timeFilter');
const recipesList = document.getElementById('recipesList');
const loadingSpinner = document.getElementById('loadingSpinner');
const recipeModal = document.getElementById('recipeModal');
const recipeDetail = document.getElementById('recipeDetail');

// Initialize on page load - only once
let initialized = false;

document.addEventListener('DOMContentLoaded', () => {
    if (!initialized) {
        initialized = true;
        setupEventListeners();
        getAllRecipes();
    }
});

// Setup event listeners - only once
function setupEventListeners() {
    // Allow Enter key to trigger search
    if (searchInput) {
        searchInput.addEventListener('keypress', (e) => {
            if (e.key === 'Enter') {
                searchRecipes();
            }
        });
    }

    if (cuisineFilter) {
        cuisineFilter.addEventListener('keypress', (e) => {
            if (e.key === 'Enter') {
                applyFilters();
            }
        });
    }

    // Close modal when clicking outside
    window.addEventListener('click', (e) => {
        if (e.target === recipeModal) {
            closeModal();
        }
    });
}

// Get all recipes - with lock to prevent duplicate requests
async function getAllRecipes() {
    if (state.requestInProgress) {
        console.warn('Request already in progress, skipping...');
        return;
    }

    try {
        state.requestInProgress = true;
        showLoadingSpinner(true);
        
        const response = await fetch(`${API_BASE_URL}`);
        if (!response.ok) throw new Error(`HTTP ${response.status}: ${response.statusText}`);
        
        const recipes = await response.json();
        displayRecipes(recipes);
    } catch (error) {
        console.error('Error fetching recipes:', error);
        showErrorMessage(`Failed to load recipes: ${error.message}`);
    } finally {
        state.requestInProgress = false;
        showLoadingSpinner(false);
    }
}

// Search recipes by title
async function searchRecipes() {
    if (state.requestInProgress) {
        console.warn('Request already in progress, skipping...');
        return;
    }

    const title = searchInput.value.trim();
    if (!title) {
        alert('Please enter a recipe title');
        return;
    }

    try {
        state.requestInProgress = true;
        showLoadingSpinner(true);
        
        const response = await fetch(`${API_BASE_URL}/search/title?title=${encodeURIComponent(title)}`);
        if (!response.ok) throw new Error(`HTTP ${response.status}: ${response.statusText}`);
        
        const recipes = await response.json();
        displayRecipes(recipes);
    } catch (error) {
        console.error('Error searching recipes:', error);
        showErrorMessage(`Search failed: ${error.message}`);
    } finally {
        state.requestInProgress = false;
        showLoadingSpinner(false);
    }
}

// Apply filters
async function applyFilters() {
    if (state.requestInProgress) {
        console.warn('Request already in progress, skipping...');
        return;
    }

    const cuisine = cuisineFilter.value.trim();
    const minRating = parseFloat(ratingFilter.value) || null;
    const maxTime = parseInt(timeFilter.value) || null;

    if (!cuisine && !minRating && !maxTime) {
        alert('Please enter at least one filter criterion');
        return;
    }

    try {
        state.requestInProgress = true;
        showLoadingSpinner(true);
        
        let recipes = [];

        // Fetch initial recipes
        if (cuisine) {
            const response = await fetch(`${API_BASE_URL}/search/cuisine?cuisine=${encodeURIComponent(cuisine)}`);
            if (!response.ok) throw new Error(`HTTP ${response.status}: ${response.statusText}`);
            recipes = await response.json();
        } else {
            const response = await fetch(`${API_BASE_URL}`);
            if (!response.ok) throw new Error(`HTTP ${response.status}: ${response.statusText}`);
            recipes = await response.json();
        }

        // Apply client-side filters
        if (minRating !== null) {
            recipes = recipes.filter(r => r.rating && r.rating >= minRating);
        }

        if (maxTime !== null) {
            recipes = recipes.filter(r => r.totalTime && r.totalTime <= maxTime);
        }

        displayRecipes(recipes);
    } catch (error) {
        console.error('Error applying filters:', error);
        showErrorMessage(`Filter failed: ${error.message}`);
    } finally {
        state.requestInProgress = false;
        showLoadingSpinner(false);
    }
}

// Clear all filters
function clearFilters() {
    searchInput.value = '';
    cuisineFilter.value = '';
    ratingFilter.value = '';
    timeFilter.value = '';
    getAllRecipes();
}

// Display recipes
function displayRecipes(recipes) {
    if (!recipes || recipes.length === 0) {
        recipesList.innerHTML = '<div class="empty-state"><h2>No recipes found</h2><p>Try adjusting your search or filters</p></div>';
        return;
    }

    recipesList.innerHTML = recipes.map(recipe => `
        <div class="recipe-card">
            <div class="recipe-card-header">
                <div class="recipe-card-title">${escapeHtml(recipe.title || 'Untitled')}</div>
                <div class="recipe-card-cuisine">${escapeHtml(recipe.cuisine || 'N/A')}</div>
            </div>
            <div class="recipe-card-body">
                <div class="recipe-info">
                    <div class="info-item">
                        <div class="info-label">Rating</div>
                        <div class="info-value">${recipe.rating ? recipe.rating.toFixed(1) : 'N/A'} ⭐</div>
                    </div>
                    <div class="info-item">
                        <div class="info-label">Total Time</div>
                        <div class="info-value">${recipe.totalTime || 'N/A'} min</div>
                    </div>
                    <div class="info-item">
                        <div class="info-label">Prep Time</div>
                        <div class="info-value">${recipe.prepTime || 'N/A'} min</div>
                    </div>
                    <div class="info-item">
                        <div class="info-label">Cook Time</div>
                        <div class="info-value">${recipe.cookTime || 'N/A'} min</div>
                    </div>
                </div>
                <div class="recipe-description">${escapeHtml(recipe.description || 'No description available')}</div>
                <div class="recipe-actions">
                    <button class="btn-view" onclick="viewRecipeDetail(${recipe.id})">View Details</button>
                    <button class="btn-delete" onclick="deleteRecipe(${recipe.id})">Delete</button>
                </div>
            </div>
        </div>
    `).join('');
}

// View recipe detail in modal
async function viewRecipeDetail(id) {
    if (state.requestInProgress) {
        console.warn('Request already in progress, skipping...');
        return;
    }

    try {
        state.requestInProgress = true;
        showLoadingSpinner(true);
        
        const response = await fetch(`${API_BASE_URL}/${id}`);
        if (!response.ok) throw new Error(`HTTP ${response.status}: ${response.statusText}`);
        
        const recipe = await response.json();
        
        let ingredientsList = '';
        if (recipe.ingredients && recipe.ingredients.length > 0) {
            ingredientsList = recipe.ingredients.map(ing => `<li>${escapeHtml(ing)}</li>`).join('');
        } else {
            ingredientsList = '<li>No ingredients listed</li>';
        }

        let instructionsList = '';
        if (recipe.instructions && recipe.instructions.length > 0) {
            instructionsList = recipe.instructions.map((inst, idx) => 
                `<li data-count="${idx + 1}">${escapeHtml(inst)}</li>`
            ).join('');
        } else {
            instructionsList = '<li>No instructions available</li>';
        }

        const nutrients = recipe.nutrients || {};

        recipeDetail.innerHTML = `
            <div class="recipe-detail">
                <div class="recipe-detail-header">
                    <div class="recipe-detail-title">${escapeHtml(recipe.title || 'Untitled')}</div>
                    <div class="recipe-detail-meta">
                        <div class="detail-item">
                            <div class="detail-label">Rating</div>
                            <div class="detail-value">${recipe.rating ? recipe.rating.toFixed(1) : 'N/A'} ⭐</div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Total Time</div>
                            <div class="detail-value">${recipe.totalTime || 'N/A'} min</div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Serves</div>
                            <div class="detail-value">${recipe.serves || 'N/A'}</div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Cuisine</div>
                            <div class="detail-value">${escapeHtml(recipe.cuisine || 'N/A')}</div>
                        </div>
                    </div>
                </div>

                <div class="recipe-detail-body">
                    ${recipe.description ? `
                        <div class="detail-section">
                            <div class="detail-section-title">Description</div>
                            <p>${escapeHtml(recipe.description)}</p>
                        </div>
                    ` : ''}

                    <div class="detail-section">
                        <div class="detail-section-title">Time Breakdown</div>
                        <ul class="ingredients-list">
                            <li><strong>Prep Time:</strong> ${recipe.prepTime || 'N/A'} minutes</li>
                            <li><strong>Cook Time:</strong> ${recipe.cookTime || 'N/A'} minutes</li>
                            <li><strong>Total Time:</strong> ${recipe.totalTime || 'N/A'} minutes</li>
                        </ul>
                    </div>

                    <div class="detail-section">
                        <div class="detail-section-title">Ingredients</div>
                        <ul class="ingredients-list">
                            ${ingredientsList}
                        </ul>
                    </div>

                    <div class="detail-section">
                        <div class="detail-section-title">Instructions</div>
                        <ol class="instructions-list">
                            ${instructionsList}
                        </ol>
                    </div>

                    ${(nutrients && Object.keys(nutrients).length > 0) ? `
                        <div class="detail-section">
                            <div class="detail-section-title">Nutrition Information</div>
                            <div class="recipe-info">
                                ${nutrients.calories ? `<div class="info-item"><div class="info-label">Calories</div><div class="info-value">${nutrients.calories}</div></div>` : ''}
                                ${nutrients.protein ? `<div class="info-item"><div class="info-label">Protein</div><div class="info-value">${nutrients.protein}</div></div>` : ''}
                                ${nutrients.fat ? `<div class="info-item"><div class="info-label">Fat</div><div class="info-value">${nutrients.fat}</div></div>` : ''}
                                ${nutrients.carbs ? `<div class="info-item"><div class="info-label">Carbs</div><div class="info-value">${nutrients.carbs}</div></div>` : ''}
                            </div>
                        </div>
                    ` : ''}

                    ${recipe.url ? `
                        <div class="detail-section">
                            <div class="detail-section-title">Source</div>
                            <p><a href="${escapeHtml(recipe.url)}" target="_blank">View Original Recipe</a></p>
                        </div>
                    ` : ''}
                </div>
            </div>
        `;

        openModal();
    } catch (error) {
        console.error('Error loading recipe details:', error);
        showErrorMessage(`Failed to load recipe details: ${error.message}`);
    } finally {
        state.requestInProgress = false;
        showLoadingSpinner(false);
    }
}

// Delete recipe
async function deleteRecipe(id) {
    if (state.requestInProgress) {
        console.warn('Request already in progress, skipping...');
        return;
    }

    if (!confirm('Are you sure you want to delete this recipe?')) {
        return;
    }

    try {
        state.requestInProgress = true;
        showLoadingSpinner(true);
        
        const response = await fetch(`${API_BASE_URL}/${id}`, {
            method: 'DELETE'
        });

        if (!response.ok) throw new Error(`HTTP ${response.status}: ${response.statusText}`);
        
        alert('Recipe deleted successfully!');
        closeModal();
        await getAllRecipes();
    } catch (error) {
        console.error('Error deleting recipe:', error);
        showErrorMessage(`Failed to delete recipe: ${error.message}`);
    } finally {
        state.requestInProgress = false;
        showLoadingSpinner(false);
    }
}

// Open modal
function openModal() {
    recipeModal.classList.add('active');
}

// Close modal
function closeModal() {
    recipeModal.classList.remove('active');
}

// Show/hide loading spinner
function showLoadingSpinner(show) {
    loadingSpinner.classList.toggle('active', show);
}

// Show error message
function showErrorMessage(message) {
    recipesList.innerHTML = `<div class="empty-state"><h2>Error</h2><p>${message}</p><button class="btn btn-primary" onclick="getAllRecipes()">Retry</button></div>`;
}

// Escape HTML to prevent XSS
function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}
