package com.example.Recipe.Sharing.recipe;

import java.util.List;
import java.util.Optional;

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

    // menyimpan resep, mengembalikan id yang dibuat sql
    public int save(Recipe recipe) {
        String sql = """
                        INSERT INTO recipes (user_id, title, description, instructions, photo_path)
                        VALUES (?,?,?,?,?)
                        RETURNING id
                """;

        return jdbcTemplate.queryForObject(sql, Integer.class,
                recipe.getUser_id(),
                recipe.getTitle(),
                recipe.getDescription(),
                recipe.getInstruction(),
                recipe.getPhoto_path());
    }

    // menghubungkan resep dengan 1 kategori
    public void addCategory(int recipeId, int caegoryId) {
        String sql = "INSERT INTO recipe_categories (recipe_id, category_id) VALUES (?,?)";
        jdbcTemplate.update(sql, recipeId, caegoryId);
    }

    // mengambil satu resep lengkap
    public Optional<Recipe> findById(int id) {
        String sql = """
                SELECT id, user_id, title, description, instructions, photo_path, created_at
                FROM recipes
                WHERE id = ?
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Recipe recipe = new Recipe();

            recipe.setId(rs.getInt("id"));
            recipe.setUser_id(rs.getInt("user_id"));
            recipe.setTitle(rs.getString("title"));
            recipe.setDescription(rs.getString("description"));
            recipe.setInstruction(rs.getString("instructions"));
            recipe.setPhoto_path(rs.getString("photo_path"));
            recipe.setCreated_at(rs.getString("created_at"));

            return recipe;
        }, id).stream().findFirst();
    }

    // mengambil nama-nama kategori milik satu resep
    public List<String> findCategoryNamesByRecipeId(int recipeId) {
        String sql = """
                SELECT c.name
                FROM categories c
                JOIN recipe_categories rc ON rc.category_id = c.id
                WHERE rc.recipe_id = ?
                ORDER BY c.name
                """;
        return jdbcTemplate.queryForList(sql, String.class, recipeId);
    }
}
