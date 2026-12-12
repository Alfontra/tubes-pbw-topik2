package com.example.Recipe.Sharing.user;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;

    public static final int PAGE_SIZE = 10;

    @Value("${app.upload-dir}")
    private String uploadDir;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // mengambil daftar pengguna
    public List<User> getUsers(String keyword, String sortDir, int page) {
        if (page < 1) {
            page = 1;
        }

        int offset = (page - 1) * PAGE_SIZE;

        return userRepository.findUsers(keyword, sortDir, PAGE_SIZE, offset);
    }

    public int getTotalPages(String keyword) {
        int totalUsers = userRepository.countUsers(keyword);

        return Math.max(1, (int) Math.ceil((double) totalUsers / PAGE_SIZE));
    }

    public void hapusFoto(String photoPath) {

        if (photoPath == null || !photoPath.startsWith("/uploads/")) {
            return;
        }

        try {
            Path folder = Paths.get(uploadDir).toAbsolutePath().normalize();

            Path foto = folder.resolve(Paths.get(photoPath)
                    .getFileName().toString()).normalize();

            if (foto.startsWith(folder)) {
                Files.deleteIfExists(foto);
            }
        } catch (Exception e) {
            System.err.println("Gagal menghapus foto: " + photoPath);
        }
    }

    public void deleteUser(int userId) {
        List<String> photoPaths = userRepository.findRecipePhotoPathsByUserId(userId);

        int deleted = userRepository.deleteById(userId);

        if (deleted == 0) {
            throw new IllegalArgumentException(
                    "Pengguna tidak ditemukan atau tidak dapat dihapus");
        }

        // hapus foto milik user yang dihapus
        for (String photo_path : photoPaths) {
            hapusFoto(photo_path);
        }
    }

}
