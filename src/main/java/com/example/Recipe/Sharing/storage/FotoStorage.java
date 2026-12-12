package com.example.Recipe.Sharing.storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

// class untuk mengurus file foto
@Service
public class FotoStorage {

    // tipe file yang diterima
    private static final Map<String, String> EKSTENSI = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp");

    private final Path folder;

    public FotoStorage(@Value("${app.upload-dir}") String uploadDir) {
        this.folder = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    // menyimpan foto ke folder uploads
    public String simpan(MultipartFile foto) throws IOException {
        // foto wajib ada
        if (foto == null || foto.isEmpty()) {
            throw new IllegalArgumentException("Foto wajib diisi");
        }

        String ekstensi = EKSTENSI.get(foto.getContentType());
        if (ekstensi == null) {
            throw new IllegalArgumentException("Foto harus berformat JPG,PNG atau WEBP");
        }

        // menggunakan unique identifier agar nama file tidak bentrok
        String namaFile = UUID.randomUUID() + ekstensi;

        Files.createDirectories(folder);
        foto.transferTo(folder.resolve(namaFile));

        // mengembalikan alamatnya yang disimpan di kolom photo_path
        return "/uploads/" + namaFile;
    }

    // menghapus foto beserta alamatnya
    public void hapus(String photoPath) {
        if (photoPath == null || !photoPath.startsWith("/uploads/")) {
            return;
        }

        try {
            // mengambil nama file
            Path foto = folder.resolve(Paths.get(photoPath).getFileName().toString());

            if (foto.startsWith(folder)) {
                Files.deleteIfExists(foto);
            }
        } catch (IOException | InvalidPathException e) {
            // gagal hapus foto
        }
    }
}
