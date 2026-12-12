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

    @Value("${app.upload-dir}")
    private String uploadDir;

    // list untuk tipe file apa saja yang diterima
    private static final Map<String, String> EKSTENSI = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp");

    // mengambil seuma resep untuk di dashboard
    public List<Recipe> getAllRecipes(Integer userId) {
        List<Recipe> recipes = recipeRepository.findAll();

        // menandai resep mana yang dimiliki oleh user
        for (Recipe recipe : recipes) {
            recipe.setMyRecipe(userId != null && recipe.getUser_id() == userId);
            recipe.setCategoryNames(getCategoryNames(recipe.getId()));
        }

        return recipes;
    }

    // method untuk menyimpan foto ke folder yang sudah dibuat
    // dan mengembalikan path folder nya
    private String simpanFoto(MultipartFile foto) throws IOException {
        if (foto == null || foto.isEmpty()) {
            throw new IllegalArgumentException("Foto wajib diisi");
        }

        String ekstensi = EKSTENSI.get(foto.getContentType());
        if (ekstensi == null) {
            throw new IllegalArgumentException("Foto harus berformat JPG, PNG, atau WEBP");
        }

        // nama file dibuat unik agar tidak bentrok
        String namaFile = UUID.randomUUID() + ekstensi;

        Path folder = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(folder);
        // menyalin nama file foto ke folder
        foto.transferTo(folder.resolve(namaFile));

        return "/uploads/" + namaFile;
    }

    // transactional: semua perintah di method ini menjadi 1 kesatuan
    // satu gagal = semua gagal
    // menambah resep, validasi, simpan foto, simpan resep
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
            hapusFoto(photoPath);
            throw e;
        }
    }

    // mengambil 1 resep by id untuk halaman detail
    public Optional<Recipe> getRecipeById(int id) {
        return recipeRepository.findById(id);
    }

    // mengambil nama nama kategori milik 1 resep 
    public List<String> getCategoryNames(int recipeId) {
        return recipeRepository.findCategoryNamesByRecipeId(recipeId);
    }

    // mengembalikan resep kalau pemilik = user login
    public Optional<Recipe> getOwnedRecipe(int id, int userId) {
        return recipeRepository.findById(id).filter(recipe -> recipe.getUser_id() == userId);
    }

    // mengambil kategori yang sudah terpilih pada satu resep untuk form edit
    public List<Category> getSelectedCategories(int recipeId) {
        return recipeRepository.findCategoriesByRecipeId(recipeId);
    }

    // memeriksa isi dari form
    private void validasiInput(String title, String description, String instruction) {
        if (title == null || title.isBlank() || description == null || description.isBlank()
                || instruction == null || instruction.isBlank()) {
            throw new IllegalArgumentException("Judul, deskripsi, dan deskripsi tidak boleh kosong");
        }
        if (description.length() > 100) {
            throw new IllegalArgumentException("Deskripsi maksimal 100 kata");
        }
    }

    // menghapus file foto dari folder uploads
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

    // method untuk mengubah resep oleh user untuk resepnya sendiri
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

    // menghapus resep milik user, lalu menghapus fotonya
    @Transactional
    public void deleteRecipe(int id, int userId) {
        Recipe recipe = getOwnedRecipe(id, userId)
                .orElseThrow(() -> new IllegalArgumentException("Resep tidak ditemukan"));

        recipeRepository.delete(id);
        hapusFoto(recipe.getPhoto_path());
    }


    public int getTotalRecipes(String keyword) {
        return recipeRepository.countSearch(keyword);
    }

    //method penghubung untuk menampilkan resep di dashboard user dengan pagination
    public List<Recipe> getPaginatedRecipes(Integer userId,String keyword, int limit, int offset) {
    List<Recipe> recipes = recipeRepository.findPaginated(keyword,limit, offset);

        for (Recipe recipe : recipes) {
            recipe.setMyRecipe(userId != null && recipe.getUser_id() == userId);
            recipe.setCategoryNames(recipeRepository.findCategoryNamesByRecipeId(recipe.getId()));
        }

    return recipes;
    }
}
