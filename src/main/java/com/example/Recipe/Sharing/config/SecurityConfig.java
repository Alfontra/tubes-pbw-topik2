package com.example.Recipe.Sharing.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

// Aplikasi memakai login sendiri (AuthController + session), jadi form login bawaan
// Spring Security tidak dipakai. Tanpa konfigurasi ini, semua halaman (termasuk
// /LoginUser) diblokir oleh Spring Security karena starter-security ada di dependency.
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                .logout(logout -> logout.disable());
        return http.build();
    }
}