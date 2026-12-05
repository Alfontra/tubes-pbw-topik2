package com.example.Recipe.Sharing.recipe;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service 
public class RecipeService {
    
    @Autowired
    private RecipeRepository recipeRepository;
    

    public RecipeService(RecipeRepository recipeRepository) {
        this.recipeRepository = recipeRepository;
    }
    
    public List<Recipe> getAllRecipes(Integer userId) {
        List<Recipe> recipes = recipeRepository.findAll();

        for (Recipe recipe : recipes) {
            recipe.setMyRecipe(userId != null && recipe.getUser_id() == userId);;
        }

        return recipes;
    }
}
