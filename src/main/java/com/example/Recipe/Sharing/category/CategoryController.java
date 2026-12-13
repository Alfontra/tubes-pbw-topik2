package com.example.Recipe.Sharing.category;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // menampilkan form tambah kategori
    @GetMapping("/tambahKategori")
    public String tambahKategori() {
        return "tambahKategori";
    }

    // menerima form tambah kategori
    @PostMapping("/tambahKategori")
    public String tambahKategori(@RequestParam String name, Model model) {
        try {
            Category category = new Category();
            category.setName(name);
            categoryService.addCategory(category);
            return "redirect:/daftarKategori";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "tambahKategori";
        }
    }

    // method untuk menghapus ketegori
    @PostMapping("/hapusKategori")
    public String hapusKategori(@RequestParam int id) {
        categoryService.deleteCategory(id);
        return "redirect:/daftarKategori";
    }
}
