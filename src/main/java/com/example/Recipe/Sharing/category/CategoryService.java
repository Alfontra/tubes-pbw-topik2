package com.example.Recipe.Sharing.category;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service 
public class CategoryService {
    
    public static final int PAGE_SIZE = 10;

    @Autowired 
    private CategoryRepository categoryRepository;

    // menampilkan semua kategori
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    // menambahkan kategori
    public void addCategory(Category category) {
        if (category.getName() == null ||
            category.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Nama kategori tidak boleh kosong");
        }

        category.setName(category.getName().trim());

        if (category.getName().length() > 50) {
            throw new IllegalArgumentException("Nama kategori maksimal 50 karakter");
        }

        if (categoryRepository.existByName(category.getName())) {
            throw new IllegalArgumentException("Kategori sudah tersedia");
        }

        categoryRepository.save(category);
    }

    public List<Category> searchCategories(String keyword, String sortDir, int page) {
        int offset = (page-1) * PAGE_SIZE;
        return categoryRepository.findCategories(keyword.trim(), sortDir, PAGE_SIZE, offset);
    }

    public int getTotalPages(String keyword) {
        int total = categoryRepository.countCategories(keyword.trim());
        return Math.max(1, (int) Math.ceil(total / (double) PAGE_SIZE));
    }

    public void deleteCategory(int id) {
        categoryRepository.delete(id);
    }
}
