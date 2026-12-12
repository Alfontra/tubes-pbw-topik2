package com.example.Recipe.Sharing.config;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import com.example.Recipe.Sharing.category.CategoryService;

@ControllerAdvice
public class GlobalExceptionHandler {
    
    private final CategoryService categoryService;

    public GlobalExceptionHandler (CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class) 
    public String fotoTerlaluBesar(Model model) {
        model.addAttribute("error", "Ukuran foto maksimal 5 MB");
        model.addAttribute("categories", categoryService.getAllCategories());
        return "tambahRecipePage";
    }
}
