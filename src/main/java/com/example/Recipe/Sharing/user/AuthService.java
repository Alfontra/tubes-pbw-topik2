package com.example.Recipe.Sharing.user;

import java.util.Optional;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    
    // hash untuk password
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    private boolean isBlank(String teks) {
        if (teks == null || teks.trim().isEmpty()) {
            return true;
        } else {
            return false;
        }
    }

    // mendaftarkan user baru dan role nya selalu user
    // melempar exception kalau datanya tidak valid
    public void register(String username, String email, String rawPass) {
        if (isBlank(email) || isBlank(username) || isBlank(rawPass)) {
            throw new IllegalArgumentException("email, username dan password tidak boleh kosong");
        }

        // email dirapikan
        String emailBersih = email.trim().toLowerCase();
        String usernameBersih = username.trim();

        if (userRepository.existByEmail(emailBersih)) {
            throw new IllegalArgumentException("email sudah terdaftar");
        } else if (userRepository.existByUsername(usernameBersih)) {
            throw new IllegalArgumentException("username sudah terdaftar");
        }

        User user = new User();
        user.setEmail(emailBersih);
        user.setUsername(usernameBersih);
        user.setPassword_hash(encoder.encode(rawPass));
        user.setRole("user");

        userRepository.save(user);
    }

    // method untuk memeriksa login
    public Optional<User> login(String email, String rawPass, String role) {
        if (isBlank(email) || isBlank(rawPass)) {
            Optional.empty();
        }

        // cek email, password dan cek role milik user
        // filter untuk menghapus user dari hasil jika 
        // role atau pass nya tidak memenuhi syarat
        return userRepository.findByEmail(email.trim().toLowerCase())
                .filter(u -> encoder.matches(rawPass, u.getPassword_hash()))
                .filter(u -> role.equals(u.getRole()));
    }
}
