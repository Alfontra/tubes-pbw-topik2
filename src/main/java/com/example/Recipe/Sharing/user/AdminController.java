package com.example.Recipe.Sharing.user;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller 
public class AdminController {
    
    // menampilkan dashboard admin
    @GetMapping("/dashboardAdmin") 
    public String dashboardAdmin() {
        return "dashboardAdmin";
    }
}
