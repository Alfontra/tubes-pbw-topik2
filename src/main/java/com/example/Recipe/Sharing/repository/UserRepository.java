package com.example.Recipe.Sharing.repository;

import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.example.Recipe.Sharing.model.User;

@Repository 
public interface UserRepository {
    void save(User user) throws Exception;
    Optional<User> findByEmail(String email);
    boolean existByEmail(String email);
    boolean existByUsername(String username);
}
