package com.example.Recipe.Sharing.recipe;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.example.Recipe.Sharing.category.Category;

@Repository
public class RecipeRepository {

    private final JdbcTemplate jdbcTemplate;

    public RecipeRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // method untuk menampilkan seluruh resep di dashboard
    // (resep terbaru ditampilkan diatas)
    public List<Recipe> findAll() {
        String sql = """
                SELECT id, user_id, title, description, photo_path
                FROM recipes
                ORDER BY created_at DESC
                """;

        // mengubah 1 baris hasil query sql menjadi objek recipe
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Recipe recipe = new Recipe();

            recipe.setId(rs.getInt("id"));
            recipe.setUser_id(rs.getInt("user_id"));
            recipe.setTitle(rs.getString("title"));
            recipe.setDescription(rs.getString("description"));
            recipe.setPhoto_path(rs.getString("photo_path"));

            return recipe;
        });
    }

    private static final String WHERE_SEARCH = """
        WHERE r.title ILIKE ? OR r.description ILIKE ?
           OR EXISTS (SELECT 1 FROM recipe_categories rc
                      JOIN categories c ON c.id = rc.category_id
                      WHERE rc.recipe_id = r.id AND c.name ILIKE ?)
        """;

    public int countSearch(String keyword) {
    String k = "%" + keyword + "%";
    Integer total = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM recipes r " + WHERE_SEARCH, Integer.class, k, k, k);
    return total != null ? total : 0;
    }

    public List<Recipe> findPaginated(String keyword, int limit, int offset) {
        String k = "%" + keyword + "%";
        String sql = "SELECT r.id, r.user_id, r.title, r.description, r.photo_path FROM recipes r "
                + WHERE_SEARCH + " ORDER BY r.created_at DESC, r.id DESC LIMIT ? OFFSET ?";
                
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Recipe recipe = new Recipe();
            recipe.setId(rs.getInt("id"));
            recipe.setUser_id(rs.getInt("user_id"));
            recipe.setTitle(rs.getString("title"));
            recipe.setDescription(rs.getString("description"));
            recipe.setPhoto_path(rs.getString("photo_path"));
            return recipe;
        }, k, k, k, limit, offset);
    }

    public Map<Integer, List<String>> findAllCategoryNames() {
        String sql = """
                SELECT rc.recipe_id, c.name
                FROM recipe_categories rc
                JOIN categories c ON c.id = rc.category_id
                ORDER BY c.name
                """;

        Map<Integer, List<String>> hasil = new HashMap<>();
        jdbcTemplate.query(sql, rs -> {
            hasil.computeIfAbsent(rs.getInt("recipe_id"), k -> new ArrayList<>())
                    .add(rs.getString("name"));
        });
        return hasil;
    }

    // menyimpan resep lalu mengembalikan id resep yang dibuat sql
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

    // menghubungkan 1 resep dengan 1 kategori
    public void addCategory(int recipeId, int caegoryId) {
        String sql = "INSERT INTO recipe_categories (recipe_id, category_id) VALUES (?,?)";
        jdbcTemplate.update(sql, recipeId, caegoryId);
    }

    public boolean categoryExist(int categoryId) {
        String sql = "SELECT EXISTS(SELECT 1 FROM categories WHERE id = ?)";
        Boolean exist = jdbcTemplate.queryForObject(sql, Boolean.class, categoryId);

        return Boolean.TRUE.equals(exist);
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
        }, id).stream().findFirst(); // mengambil hasil ayng pertama muncul
    }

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

    // kategori milik satu resep (untuk dropdown)
    public List<Category> findCategoriesByRecipeId(int recipeId) {
        String sql = """
                    SELECT c.id, c.name
                    FROM categories c
                    JOIN recipe_categories rc ON rc.category_id = c.id
                    WHERE rc.recipe_id = ?
                    ORDER BY c.name
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Category category = new Category();
            category.setId(rs.getInt("id"));
            category.setName(rs.getString("name"));
            return category;
        }, recipeId);
    }

    // mengubah judul, deskripsi, dan instruksi
    public void update(Recipe recipe) {
        String sql = "UPDATE recipes SET title = ?, description = ?, instructions = ? WHERE id = ?";
        jdbcTemplate.update(sql, recipe.getTitle(), recipe.getDescription(),
                recipe.getInstruction(), recipe.getId());
    }

    public void deleteCategories(int recipeId) {
        jdbcTemplate.update("DELETE FROM recipe_categories WHERE recipe_id = ?", recipeId);
    }

    // menghapus 1 resep (on delete cascade)
    public void delete(int id) {
        jdbcTemplate.update("DELETE FROM recipes WHERE id = ?", id);
    }

    // menghitung resep yang judul, deskripsi, atau kategorinya mengandung keyword
    public int countSearch(String keyword) {
        String sql = """
                SELECT COUNT(*)
                FROM recipes r
                WHERE r.title ILIKE ?
                   OR r.description ILIKE ?
                   OR EXISTS (
                        SELECT 1
                        FROM recipe_categories rc
                        JOIN categories c ON c.id = rc.category_id
                        WHERE rc.recipe_id = r.id AND c.name ILIKE ?
                   )
                """;
        String pola = "%" + keyword + "%";
        Integer total = jdbcTemplate.queryForObject(sql, Integer.class, pola, pola, pola);
        return total == null ? 0 : total;
    }

    // mengambil resep untuk satu halaman (terbaru di atas) dengan filter yang sama
    public List<Recipe> findPaginated(String keyword, int limit, int offset) {
        String sql = """
                SELECT r.id, r.user_id, r.title, r.description, r.photo_path
                FROM recipes r
                WHERE r.title ILIKE ?
                   OR r.description ILIKE ?
                   OR EXISTS (
                        SELECT 1
                        FROM recipe_categories rc
                        JOIN categories c ON c.id = rc.category_id
                        WHERE rc.recipe_id = r.id AND c.name ILIKE ?
                   )
                ORDER BY r.created_at DESC
                LIMIT ? OFFSET ?
                """;
        String pola = "%" + keyword + "%";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Recipe recipe = new Recipe();
            recipe.setId(rs.getInt("id"));
            recipe.setUser_id(rs.getInt("user_id"));
            recipe.setTitle(rs.getString("title"));
            recipe.setDescription(rs.getString("description"));
            recipe.setPhoto_path(rs.getString("photo_path"));
            return recipe;
        }, pola, pola, pola, limit, offset);
    }
}
