package com.example.Recipe.Sharing.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.Recipe.Sharing.repository.RecipeRepository;

@Service 
public class RecipeService {
    
    @Autowired
    private RecipeRepository recipeRepository;
    
}
