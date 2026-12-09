package com.example.Recipe.Sharing.user;

import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;

@Controller
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    private String prosesLogin(String email, String password, String role,
            String halamanSukses, String halamanGagal,
            HttpSession session, Model model) {
        Optional<User> user = authService.login(email, password, role);

        if (user.isEmpty()) {
            model.addAttribute("error", "Email atau password salah");
            return halamanGagal;
        }

        session.setAttribute("userId", user.get().getId());
        session.setAttribute("username", user.get().getUsername());
        session.setAttribute("role", user.get().getRole());
        return halamanSukses;
    }

    @GetMapping("/")
    public String home() {
        return "LoginUser";
    }

    @GetMapping("/LoginUser")
    public String showLoginUserPage() {
        return "LoginUser";
    }

    @PostMapping("/LoginUser")
    public String login(@RequestParam String email,
            @RequestParam String password,
            HttpSession session,
            Model model) {
        return prosesLogin(email, password, "user", "redirect:/dashboardUser", "LoginUser", session, model);
    }

    @GetMapping("/LoginAdmin")
    public String showLoginAdminPage() {
        return "LoginAdmin";
    }

    @PostMapping("/LoginAdmin")
    public String loginAdmin(@RequestParam String email,
            @RequestParam String password,
            HttpSession session,
            Model model) {
        return prosesLogin(email, password, "admin", "redirect:/dashboardAdmin", "LoginAdmin", session, model);
    }

    @GetMapping("/SignUp")
    public String showSignupUserPage() {
        return "SignUp";
    }

    @PostMapping("/SignUp")
    public String signUp(@RequestParam String username,
            @RequestParam String email,
            @RequestParam String password,
            Model model) {
        try {
            authService.register(username, email, password);
            return "redirect:/LoginUser";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "SignUp";
        }
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/LoginUser";
    }

}