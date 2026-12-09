package com.example.Recipe.Sharing.recipe;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.example.Recipe.Sharing.category.Category;

@Service
public class RecipeService {

    private RecipeRepository recipeRepository;

    public RecipeService(RecipeRepository recipeRepository) {
        this.recipeRepository = recipeRepository;
    }

    public List<Recipe> getAllRecipes(Integer userId) {
        List<Recipe> recipes = recipeRepository.findAll();

        for (Recipe recipe : recipes) {
            recipe.setMyRecipe(userId != null && recipe.getUser_id() == userId);
            recipe.setCategoryNames(getCategoryNames(recipe.getId()));
        }

        return recipes;
    }

    @Value("${app.upload-dir}")
    private String uploadDir;

    private static final Map<String, String> EKSTENSI = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp");

    private String simpanFoto(MultipartFile foto) throws IOException {
        if (foto == null || foto.isEmpty()) {
            throw new IllegalArgumentException("Foto wajib diisi");
        }

        String ekstensi = EKSTENSI.get(foto.getContentType());
        if (ekstensi == null) {
            throw new IllegalArgumentException("Foto harus berformat JPG, PNG, atau WEBP");
        }

        String namaFile = UUID.randomUUID() + ekstensi;

        Path folder = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(folder);
        foto.transferTo(folder.resolve(namaFile));

        return "/uploads/" + namaFile;
    }

    @Transactional
    public void addRecipe(int userId, String title, String description, String instruction,
            List<Integer> categoryIds, MultipartFile photo) throws IOException {

        if (title == null || title.isBlank() || description == null || description.isBlank()
                || instruction == null || instruction.isBlank()) {
            throw new IllegalArgumentException("Judul, deskripsi, dan instruksi tidak boleh kosong");
        }

        if (description.length() > 100) {
            throw new IllegalArgumentException("Deskripsi maksimal 100 karakter");
        }

        String photoPath = simpanFoto(photo);

        try {
            Recipe recipe = new Recipe();
            recipe.setUser_id(userId);
            recipe.setTitle(title);
            recipe.setDescription(description);
            recipe.setInstruction(instruction);
            recipe.setPhoto_path(photoPath);

            int recipeId = recipeRepository.save(recipe);

            if (categoryIds != null) {
                for (Integer categoryId : categoryIds) {
                    recipeRepository.addCategory(recipeId, categoryId);
                }
            }
        } catch (RuntimeException e) {
            Files.deleteIfExists(Paths.get(uploadDir).toAbsolutePath().normalize()
                    .resolve(Paths.get(photoPath).getFileName().toString()));
            throw e;
        }
    }

    public Optional<Recipe> getRecipeById(int id) {
        return recipeRepository.findById(id);
    }

    public List<String> getCategoryNames(int recipeId) {
        return recipeRepository.findCategoryNamesByRecipeId(recipeId);
    }

    // mengembalikan resep kalau pemilik = user login
    public Optional<Recipe> getOwnedRecipe(int id, int userId) {
        return recipeRepository.findById(id).filter(recipe -> recipe.getUser_id() == userId);
    }

    public List<Category> getSelectedCategories(int recipeId) {
        return recipeRepository.findCategoriesByRecipeId(recipeId);
    }

    private void validasiInput(String title, String description, String instruction) {
        if (title == null || title.isBlank() || description == null || description.isBlank()
                || instruction == null || instruction.isBlank()) {
            throw new IllegalArgumentException("Judul, deskripsi, dan deskripsi tidak boleh kosong");
        }
        if (description.length() > 100) {
            throw new IllegalArgumentException("Deskripsi maksimal 100 kata");
        }
    }

    private void hapusFoto(String photoPath) {
        if (photoPath == null || !photoPath.startsWith("/uploads/")) {
            return;
        }
        try {
            Path folder = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.deleteIfExists(folder.resolve(Paths.get(photoPath).getFileName().toString()));
        } catch (IOException e) {
            // gagal hapus file
        }
    }

    @Transactional
    public void updateRecipe(int id, int userId, String title, String description,
            String instruction, List<Integer> categoryIds) {
        Recipe recipe = getOwnedRecipe(id, userId)
                .orElseThrow(() -> new IllegalArgumentException("Resep tidak ditemukan"));

        validasiInput(title, description, instruction);

        recipe.setTitle(title.trim());
        recipe.setDescription(description.trim());
        recipe.setInstruction(instruction.trim());
        recipeRepository.update(recipe);

        // hapus kategori lama, lalu isi ulang dengan yang baru
        recipeRepository.deleteCategories(id);
        if (categoryIds != null) {
            for (Integer categoryId : categoryIds.stream().distinct().toList()) {
                recipeRepository.addCategory(id, categoryId);
            }
        }
    }

    @Transactional
    public void deleteRecipe(int id, int userId) {
        Recipe recipe = getOwnedRecipe(id, userId)
                .orElseThrow(() -> new IllegalArgumentException("Resep tidak ditemukan"));

        recipeRepository.delete(id);
        hapusFoto(recipe.getPhoto_path());
    }
}
