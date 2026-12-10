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

    // menampilkan page daftar kategori, search, urutan dan halaman
    @GetMapping("/daftarKategori")
    public String daftarKategori(@RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "asc") String sort,
            @RequestParam(defaultValue = "1") int page,
            Model model) {
        String sortDir = "desc".equalsIgnoreCase(sort) ? "desc" : "asc";
        int totalPages = categoryService.getTotalPages(keyword);
        int currentPage = Math.min(Math.max(page, 1), totalPages);

        model.addAttribute("categories", categoryService.searchCategories(keyword, sortDir, currentPage));
        model.addAttribute("keyword", keyword);
        model.addAttribute("sort", sortDir);
        model.addAttribute("page", currentPage);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("startNo", (currentPage-1) * CategoryService.PAGE_SIZE);
        return "daftarKategori";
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
