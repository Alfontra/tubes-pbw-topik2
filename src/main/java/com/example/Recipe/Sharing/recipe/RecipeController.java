package com.example.Recipe.Sharing.recipe;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.example.Recipe.Sharing.category.CategoryService;
import com.example.Recipe.Sharing.config.PaginationUtil;

import jakarta.servlet.http.HttpSession;

@Controller
public class RecipeController {

    private final RecipeService recipeService;
    private final CategoryService categoryService;

    public RecipeController(RecipeService recipeService, CategoryService categoryService) {
        this.recipeService = recipeService;
        this.categoryService = categoryService;
    }

    // menampilkan semua resep
    @GetMapping("/dashboardUser")
    public String dashboardUser(@RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "") String keyword, HttpSession session, Model model) {
        // mengambil userId untuk menandai kepemilikan resep
        Integer userId = (Integer) session.getAttribute("userId");
        String k = keyword.trim();

        PaginationUtil.paginate(model, "recipes", page, 12, recipeService.getTotalRecipes(k),
                (limit, offset) -> recipeService.getPaginatedRecipes(userId, k, limit, offset));

        model.addAttribute("keyword", k);
        return "dashboardUser";
    }

    // menampilkan form tambah resep dan all kategori untuk dropdown
    @GetMapping("/tambahRecipe")
    public String showTambahRecipe(Model model) {
        model.addAttribute("categories", categoryService.getAllCategories());
        return "tambahRecipePage";
    }

    // menerima form tambah resep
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

    // menampilkan halaman isi resep berisi deatil resep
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

    // menampilkan form edit resep (khusus pemilik resep)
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

    // menerima form edit resep
    @PostMapping("/editRecipe")
    public String editRecipe(@RequestParam int id,
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam String instruction,
            @RequestParam(required = false) List<Integer> categoryIds,
            HttpSession session,
            Model model) {
        Integer userId = (Integer) session.getAttribute("userId");

        if (userId == null) {
            return "redirect:/LoginUser";
        }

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

        try {
            recipeService.deleteRecipe(id, userId);
        } catch (IllegalArgumentException e) {
            // bukan resep milik user ini: tidak dihapus
        }

        return "redirect:/dashboardUser";
    }

}
