package com.example.Recipe.Sharing.category;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class CategoryRepository {

    private final JdbcTemplate jdbcTemplate;

    public CategoryRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // mengembalikan nilai kategori berdasarkan keyword di search
    // dan tidak peduli huruf besar/kecil
    public int countCategories(String keyword) {
        String sql = """
                SELECT COUNT(*)
                FROM categories
                WHERE LOWER(name) LIKE LOWER(?)
                """;
        Integer count = jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                "%" + keyword + "%");

        return count != null ? count : 0;
    }

    // mengembalikan seluruh kategori (untuk dropdown)
    public List<Category> findAll() {
        String sql = "SELECT * FROM categories";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Category category = new Category();

            category.setId(rs.getInt("id"));
            category.setName(rs.getString("name"));

            return category;
        });
    }

    //Menghitung total seluruh resep di database untuk paginasi
    public int countAll() {
        String sql = "SELECT COUNT(*) FROM categories";
        Integer total = jdbcTemplate.queryForObject(sql, Integer.class);
        return (total != null) ? total : 0;
    }
    
    //mengambil resep per halaman menggunakan LIMIT dan OFFSET
    public List<Category> findPaginated(int limit, int offset) {
        String sql = """
                SELECT id, name
                FROM categories
                ORDER BY id ASC
                LIMIT ? OFFSET ?
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Category category = new Category();
            category.setId(rs.getInt("id"));
            category.setName(rs.getString("name"));
            return category;
        }, limit, offset);
    }

    // mencari kategori berdasarkan keyword dan diurutkan berdasarkan nama
    public List<Category> findCategories(String keyword, String sortDir, int limit, int offset) {
        String direction;

        if (sortDir.equalsIgnoreCase("desc")) {
            direction = "DESC";
        } else {
            direction = "ASC";
        }

        String sql = """
                SELECT id, name
                FROM categories
                WHERE LOWER(name) LIKE LOWER(?)
                ORDER BY name %s
                LIMIT ? OFFSET ?
                """.formatted(direction);

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> {
                    Category category = new Category();

                    category.setId(rs.getInt("id"));
                    category.setName(rs.getString("name"));
                    return category;
                },
                "%" + keyword + "%",
                limit,
                offset);
    }

    // memeriksa keberadaan kategori
    public boolean existByName(String name) {
        String sql = """
                SELECT EXISTS(
                SELECT 1 FROM categories
                WHERE LOWER(name) = LOWER(?)
                )
                """;

        Boolean exists = jdbcTemplate.queryForObject(
                sql,
                Boolean.class,
                name);

        return Boolean.TRUE.equals(exists);
    }

    // menambahkan kategori
    public int save(Category category) {
        String sql = "INSERT INTO categories (name) VALUES (?)";
        return jdbcTemplate.update(sql, category.getName());
    }

    // menghapus kategori
    public void delete(int id) {
        jdbcTemplate.update("DELETE FROM categories WHERE id = ?", id);
    }

    public List<CategoryUsage> getCategoryStatistics() {

        // left join karena kategori tetap
        // ditampilkan walaupun jumlah resep = 0
        String sql = """
                    SELECT c.name, COUNT(rc.recipe_id) AS total
                    FROM categories c
                    LEFT JOIN recipe_categories rc ON rc.category_id = c.id
                    GROUP BY c.id, c.name
                    ORDER BY total DESC, c.name ASC
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            return new CategoryUsage(
                    rs.getString("name"),
                    rs.getInt("total"));
        });
    }
}
