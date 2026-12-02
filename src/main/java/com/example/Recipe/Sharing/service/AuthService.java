package com.example.Recipe.Sharing.service;

import java.util.Optional;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.Recipe.Sharing.model.User;
import com.example.Recipe.Sharing.repository.UserRepository;

@Service 
public class AuthService {
    
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthService(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    private boolean isBlank(String teks) {
        if (teks == null || teks.trim().isEmpty()) {
            return false;
        }else{
            return true;
        }
    }

    public void register(String email, String username, String rawPass) {
        if (isBlank(email) || isBlank(username) || isBlank(rawPass)) {
            throw new IllegalArgumentException("email, username dan password tidak boleh kosong");
        }

        String emailBersih = email.trim().toLowerCase();

        if (userRepository.existByEmail(emailBersih)) {
            throw new IllegalArgumentException("email sudah terdaftar");
        }else if (userRepository.existByUsername(username)) {
            throw new IllegalArgumentException("username sudah terdaftar");
        }

        User user = new User();
        user.setEmail(emailBersih);
        user.setUsername(username);
        user.setPassword_hash(encoder.encode(rawPass));
        user.setRole("user");
    }

    public Optional<User> login(String email, String rawPass, String role){
        if (isBlank(email) || isBlank(rawPass)) {
            Optional.empty();
        }

        return userRepository.findByEmail(email.trim().toLowerCase())
                .filter(u -> encoder.matches(rawPass, u.getPassword_hash()))
                .filter(u -> role.equals(u.getRole()));
    }
}
