package com.example.Recipe.Sharing.recipe;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.example.Recipe.Sharing.category.CategoryService;

import jakarta.servlet.http.HttpSession;

@Controller
public class RecipeController {

    private final RecipeService recipeService;
    private final CategoryService categoryService;

    public RecipeController(RecipeService recipeService, CategoryService categoryService) {
        this.recipeService = recipeService;
        this.categoryService = categoryService;
    }

    @GetMapping("/dashboardUser")
    public String dashboardUser(HttpSession session, Model model) {
        Integer userId = (Integer) session.getAttribute("userId");
        model.addAttribute("recipes", recipeService.getAllRecipes(userId));
        return "dashboardUser";
    }

    @GetMapping("/tambahRecipe")
    public String showTambahRecipe(Model model) {
        model.addAttribute("categories", categoryService.getAllCategories());
        return "tambahRecipePage";
    }

    @PostMapping("/tambahRecipe")
    public String tambahRecipe(@RequestParam String title,
            @RequestParam String description,
            @RequestParam String instruction,
            @RequestParam(required = false) List<Integer> categoryIds,
            @RequestParam(required = false) MultipartFile photo,
            HttpSession session,
            Model model) {

        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/LoginUser";
        }

        try {
            recipeService.addRecipe(userId, title, description, instruction, categoryIds, photo);
            return "redirect:/dashboardUser";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        } catch (IOException e) {
            model.addAttribute("error", "Gagal menyimpan foto, coba lagi");
        }

        model.addAttribute("categories", categoryService.getAllCategories());
        return "tambahRecipePage";
    }

    @GetMapping("/isiResep")
    public String isiResep(@RequestParam int id, Model model) {
        Optional<Recipe> recipe = recipeService.getRecipeById(id);

        if (recipe.isEmpty()) {
            return "redirect:/dashboardUser"; // id tidak ditemukan
        }

        model.addAttribute("recipe", recipe.get());
        model.addAttribute("categories", recipeService.getCategoryNames(id));
        return "IsiResep";
    }

    @GetMapping("/editRecipe")
    public String showeditRecipe(@RequestParam int id, HttpSession session, Model model) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/LoginUser";
        }

        Optional<Recipe> recipe = recipeService.getOwnedRecipe(id, userId);
        if (recipe.isEmpty()) {
            return "redirect:/dashboardUser";
        }

        model.addAttribute("recipe", recipe.get());
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("selectedCategories", recipeService.getSelectedCategories(id));
        return "editRecipe";
    }

    @PostMapping("/editRecipe")
    public String editRecipe(@RequestParam int id,
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam String instruction,
            @RequestParam(required = false) List<Integer> categoryIds,
            HttpSession session,
            Model model) {
        Integer userId = (Integer) session.getAttribute("userId");

        try {
            recipeService.updateRecipe(id, userId, title, description, instruction, categoryIds);
            return "redirect:/isiResep?id=" + id;
        } catch (IllegalArgumentException e) {
            Optional<Recipe> recipe = recipeService.getOwnedRecipe(id, userId);
            if (recipe.isEmpty()) {
                return "redirect:/dashboardUser";
            }
            model.addAttribute("error", e.getMessage());
            model.addAttribute("recipe", recipe.get());
            model.addAttribute("categories", categoryService.getAllCategories());
            model.addAttribute("selectedCategories", recipeService.getSelectedCategories(id));
            return "editRecipe";
        }
    }

    @PostMapping("/deleteRecipe")
    public String deleteRecipe(@RequestParam int id, HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/LoginUser";
        }

        recipeService.deleteRecipe(id, userId);

        return "redirect:/dashboardUser";
    }
}
