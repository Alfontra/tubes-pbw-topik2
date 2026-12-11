package com.example.Recipe.Sharing.category;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CategoryUsage {
    
    private String categoryName;
    private int recipeCount;
}
