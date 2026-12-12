package com.example.Recipe.Sharing.user;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.Recipe.Sharing.category.CategoryService;
import com.example.Recipe.Sharing.category.CategoryUsage;

@Controller
public class AdminController {

    private final UserService userService;
    private final CategoryService categoryService;

    public AdminController(UserService userService, CategoryService categoryService) {
        this.userService = userService;
        this.categoryService = categoryService;
    }

    // menampilkan dashboard admin
    @GetMapping("/dashboardAdmin")
    public String dashboardAdmin(Model model) {
        List<CategoryUsage> stats = categoryService.getCategoryStatistics();

        // menghasilkan jumlah resep terbanyak, dipakai untuk
        // menghitung di grafik
        int maxCount = stats.stream().mapToInt(CategoryUsage::getRecipeCount).max().orElse(1);

        model.addAttribute("categoryStats", stats);
        model.addAttribute("maxCount", Math.max(1, maxCount));

        return "dashboardAdmin";
    }

    // menampilkan daftar pengguna
    @GetMapping("/daftarPengguna")
    public String daftarPengguna(@RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "asc") String sort, @RequestParam(defaultValue = "1") int page, Model model) {
        int totalPages = userService.getTotalPages(keyword);

        if (page < 1) {
            page = 1;
        }

        if (totalPages > 0 && page > totalPages) {
            page = totalPages;
        }

        model.addAttribute("users", userService.getUsers(keyword, sort, page));
        model.addAttribute("keyword", keyword);
        model.addAttribute("sort", sort);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageCount", totalPages);
        return "daftarPengguna";
    }

    @PostMapping("/hapusPengguna")
    public String hapusPengguna(@RequestParam int id) {
        try {
            userService.deleteUser(id);
        } catch (IllegalArgumentException e) {
            // kondisi jika pengguna tidak ditemukan
        }

        return "redirect:/daftarPengguna";
    }

    // menampilkan page daftar kategori, search, urutan dan halaman
    @GetMapping("/daftarKategori")
    public String daftarKategori(@RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "asc") String sort, @RequestParam(defaultValue = "1") int page, Model model) {
        String sortDir = "desc".equalsIgnoreCase(sort) ? "desc" : "asc";

        int totalPages = categoryService.getTotalPages(keyword);

        if (page < 1) {
            page = 1;
        }

        if (totalPages > 0 && page > totalPages) {
            page = totalPages;
        }

        model.addAttribute("categories", categoryService.searchCategories(keyword, sortDir, page));
        model.addAttribute("keyword", keyword);
        model.addAttribute("sort", sortDir);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageCount", totalPages);
        return "daftarKategori";
    }
}
