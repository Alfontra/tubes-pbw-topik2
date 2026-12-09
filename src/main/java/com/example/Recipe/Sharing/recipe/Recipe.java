package com.example.Recipe.Sharing.recipe;

import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@NoArgsConstructor 
@AllArgsConstructor 
public class Recipe {
    private int id;
    private int user_id;
    private String title;
    private String description;
    private String instruction;
    private String photo_path;
    private String created_at;
    private boolean myRecipe;
    private List<String> categoryNames = new ArrayList<>();
}
