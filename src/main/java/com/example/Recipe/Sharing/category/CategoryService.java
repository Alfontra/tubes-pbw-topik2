package com.example.Recipe.Sharing.category;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service 
public class CategoryService {
    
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

        if (categoryRepository.existByName(category.getName())) {
            throw new IllegalArgumentException("Kategori sudah tersedia");
        }

        categoryRepository.save(category);
    }
}
