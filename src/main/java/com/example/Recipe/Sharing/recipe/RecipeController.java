package com.example.Recipe.Sharing.recipe;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpSession;

@Controller 
public class RecipeController {
    
    private final RecipeService recipeService;

    public RecipeController(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

    @GetMapping("/dashboardUser")
    public String dashboardUser(HttpSession session, Model model) {
        Integer userId = (Integer) session.getAttribute("userId");
        model.addAttribute("recipes", recipeService.getAllRecipes(userId));
        return "dashboardUser";
    }

    @GetMapping("/tambahRecipePage")
    public String TambahRecipePage(HttpSession session, Model model){
        return "tambahRecipePage";
    }
}
