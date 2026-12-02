package com.example.Recipe.Sharing.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor 
@AllArgsConstructor  
public class User {
    private int id;
    private String username;
    private String email;
    private String password_hash;
    private String role;
}
