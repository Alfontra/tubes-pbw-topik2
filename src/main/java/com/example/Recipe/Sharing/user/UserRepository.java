package com.example.Recipe.Sharing.user;

import java.util.Optional;

import org.springframework.stereotype.Repository;

@Repository 
public interface UserRepository {
    void save(User user);
    // mencari user by email
    Optional<User> findByEmail(String email);
    // memeriksa apakah email sudah dipakai
    boolean existByEmail(String email);
    // mmeriksa username
    boolean existByUsername(String username);
}
