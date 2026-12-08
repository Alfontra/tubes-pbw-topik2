package com.example.Recipe.Sharing.recipe;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class RecipeRepository {

    private final JdbcTemplate jdbcTemplate;

    public RecipeRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Recipe> findAll() {
        String sql = """
        SELECT id, user_id, title, photo_path
        FROM recipes
        ORDER BY created_at DESC
        """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Recipe recipe = new Recipe();

            recipe.setId(rs.getInt("id"));
            recipe.setUser_id(rs.getInt("user_id"));
            recipe.setTitle(rs.getString("title"));
            recipe.setPhoto_path(rs.getString("photo_path"));

            return recipe;
        });
    }
}
