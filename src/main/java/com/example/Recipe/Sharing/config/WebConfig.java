package com.example.Recipe.Sharing.config;

import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    // folder untuk menyimpan foto ayng diunggah
    @Value("${app.upload-dir}")
    private String uploadDir;

    // agar browser bisa membaca gambar yang ada di dalam folder uploads
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path folder = Paths.get(uploadDir).toAbsolutePath().normalize();

        // baut folder uploads jika belum ada
        folder.toFile().mkdirs();

        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(folder.toUri().toString());
    }

    // satpam agar user tidak bisa mengakses admin
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // untuk user, tinggal login saja
        registry.addInterceptor(new AuthInterceptor("user"))
                .addPathPatterns("/dashboardUser", "/tambahRecipe", "/editRecipe",
                        "/deleteRecipe", "/isiResep");

        // untuk admin, harus memiliki role admin
        registry.addInterceptor(new AuthInterceptor("admin"))
                .addPathPatterns(
                        "/dashboardAdmin",
                        "/daftarPengguna",
                        "/hapusPengguna",
                        "/daftarKategori",
                        "/tambahKategori",
                        "/hapusKategori");
    }
}
