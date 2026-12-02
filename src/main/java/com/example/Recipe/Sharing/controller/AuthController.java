package com.example.Recipe.Sharing.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.Recipe.Sharing.model.User;
import com.example.Recipe.Sharing.service.AuthService;

import jakarta.servlet.http.HttpSession;

@Controller // Pastikan menggunakan @Controller (bukan @RestController)
public class AuthController {

    @Autowired 
    private AuthService authService;

    @GetMapping ("/")
    public String home() {
        return "LoginUser";
    }

    @GetMapping("/LoginUser")
    public String showLoginUserPage() {
        return "LoginUser";
    }

    // @PostMapping("/LoginUser")
    // public String login(@RequestParam String username, 
    //                     @RequestParam String password,
    //                     HttpSession session,
    //                     Model model ){
    //                         return "";
    //                     }

    @GetMapping ("/LoginAdmin")
    public String showLoginAdminPage() {
        return "LoginAdmin";
    }

    @GetMapping ("/SignUp")
    public String showSignupUserPage() {
        return "SignUp";
    }

    
}