package com.example.Recipe.Sharing.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller // Pastikan menggunakan @Controller (bukan @RestController)
public class AuthController {

    @GetMapping ("/")
    public String home() {
        return "LoginUser";
    }

    @GetMapping("/LoginUser")
    public String showLoginUserPage() {
        return "LoginUser"; // Merujuk ke templates/LoginUser.html
    }

    @GetMapping ("/LoginAdmin")
    public String showLoginAdminPage() {
        return "LoginAdmin";
    }

    @GetMapping ("/SignUp")
    public String showSignupUserPage() {
        return "SignUp";
    }
}