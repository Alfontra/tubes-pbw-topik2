package com.example.Recipe.Sharing.user;

import java.util.Optional;

import org.springframework.stereotype.Repository;

@Repository 
public interface UserRepository {
    void save(User user);
    Optional<User> findByEmail(String email);
    boolean existByEmail(String email);
    boolean existByUsername(String username);
}
