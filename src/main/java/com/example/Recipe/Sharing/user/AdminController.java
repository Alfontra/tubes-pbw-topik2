package com.example.Recipe.Sharing.user;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.Recipe.Sharing.category.CategoryService;

@Controller
public class AdminController {

    private final UserService userService;
    private final CategoryService categoryService;
    public static final int PAGE_SIZE = 10;

    public AdminController(UserService userService, CategoryService categoryService) {
        this.userService = userService;
        this.categoryService = categoryService;
    }

    // menampilkan dashboard admin
    @GetMapping("/dashboardAdmin")
    public String dashboardAdmin(Model model) {
        model.addAttribute("categoryStats",
                categoryService.getCategoryStatistics());

        return "dashboardAdmin";
    }

    // menampilkan daftar pengguna
    @GetMapping("/daftarPengguna")
    public String daftarPengguna(@RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "ASC") String sort,
            @RequestParam(defaultValue = "1") int page,
            Model model) {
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
        model.addAttribute("page", page);
        model.addAttribute("totalPages", totalPages);

        model.addAttribute("startsNo", (page - 1) * PAGE_SIZE);

        return "daftarPengguna";
    }

    @PostMapping("/hapusPengguna")
    public String hapusPengguna(@RequestParam int id) {
        userService.deleteUser(id);

        return "redirect:/daftarPengguna";
    }
}
