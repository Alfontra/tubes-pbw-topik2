package com.example.Recipe.Sharing.recipe;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.example.Recipe.Sharing.category.Category;
import com.example.Recipe.Sharing.storage.FotoStorage;

@Service
public class RecipeService {

    private final RecipeRepository recipeRepository;
    private final FotoStorage fotoStorage;

    public RecipeService(RecipeRepository recipeRepository, FotoStorage fotoStorage) {
        this.recipeRepository = recipeRepository;
        this.fotoStorage = fotoStorage;
    }

    // mengambil seuma resep untuk di dashboard
    public List<Recipe> getAllRecipes(Integer userId) {
        List<Recipe> recipes = recipeRepository.findAll();
        Map<Integer, List<String>> kategori = recipeRepository.findAllCategoryNames();

        // menandai resep mana yang dimiliki oleh user
        for (Recipe recipe : recipes) {
            recipe.setMyRecipe(userId != null && recipe.getUser_id() == userId);
            recipe.setCategoryNames(kategori.getOrDefault(recipe.getId(), List.of()));
        }

        return recipes;
    }

    // validasi kategori untuk aturan tambah dan edit resep
    // kategori tidak boleh kosong
    private List<Integer> validasiKategori(List<Integer> categoryIds) {
        if (categoryIds == null || categoryIds.isEmpty()) {
            throw new IllegalArgumentException("Pilih minimal satu kategori");
        }

        List<Integer> kategoriUnik = categoryIds.stream().distinct().toList();

        for (Integer categoryId : kategoriUnik) {
            if (categoryId == null) {
                throw new IllegalArgumentException("ID kategori tidak valid");
            }

            if (!recipeRepository.categoryExist(categoryId)) {
                throw new IllegalArgumentException("Kategori yang dipilih tidak ditemukan");
            }
        }

        return kategoriUnik;
    }

    // memeriksa isi dari form
    private void validasiInput(String title, String description, String instruction) {
        if (title == null || title.isBlank() || description == null || description.isBlank()
                || instruction == null || instruction.isBlank()) {
            throw new IllegalArgumentException("Judul, deskripsi, dan instuksi tidak boleh kosong");
        }

        if (title.trim().length() > 150) {
            throw new IllegalArgumentException("Judul maksimal 150 karakter");
        }

        if (description.length() > 100) {
            throw new IllegalArgumentException("Deskripsi maksimal 100 karakter");
        }
    }

    // transactional: semua perintah di method ini menjadi 1 kesatuan
    // satu gagal = semua gagal
    // menambah resep, validasi, simpan foto, simpan resep
    @Transactional
    public void addRecipe(int userId, String title, String description, String instruction,
            List<Integer> categoryIds, MultipartFile photo) throws IOException {

        validasiInput(title, description, instruction);

        List<Integer> kategoriValid = validasiKategori(categoryIds);

        String photoPath = fotoStorage.simpan(photo);

        try {
            Recipe recipe = new Recipe();
            recipe.setUser_id(userId);
            recipe.setTitle(title.trim());
            recipe.setDescription(description.trim());
            recipe.setInstruction(instruction.trim());
            recipe.setPhoto_path(photoPath.trim());

            int recipeId = recipeRepository.save(recipe);

            for (Integer categoryId : kategoriValid) {
                recipeRepository.addCategory(recipeId, categoryId);
            }
        } catch (RuntimeException e) {
            // kondisi jika db gagal
            fotoStorage.hapus(photoPath);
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

    // method untuk mengubah resep oleh user untuk resepnya sendiri
    @Transactional
    public void updateRecipe(int id, int userId, String title, String description,
            String instruction, List<Integer> categoryIds) {
        Recipe recipe = getOwnedRecipe(id, userId)
                .orElseThrow(() -> new IllegalArgumentException("Resep tidak ditemukan"));

        validasiInput(title, description, instruction);
        List<Integer> kategoriValid = validasiKategori(categoryIds);

        recipe.setTitle(title.trim());
        recipe.setDescription(description.trim());
        recipe.setInstruction(instruction.trim());
        recipeRepository.update(recipe);

        // hapus kategori lama, lalu isi ulang dengan yang baru
        recipeRepository.deleteCategories(id);

        for (Integer categoryId : kategoriValid) {
            recipeRepository.addCategory(id, categoryId);
        }

    }

    // menghapus resep milik user, lalu menghapus fotonya
    @Transactional
    public void deleteRecipe(int id, int userId) {
        Recipe recipe = getOwnedRecipe(id, userId)
                .orElseThrow(() -> new IllegalArgumentException("Resep tidak ditemukan"));

        recipeRepository.delete(id);
        fotoStorage.hapus(recipe.getPhoto_path());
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
