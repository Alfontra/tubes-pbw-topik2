package com.example.Recipe.Sharing.user;

import java.util.List;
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

    List<User> findUsers(String keyword, String sortDir, int limit, int offset);

    int countUsers(String keyword);

    List<String> findRecipePhotoPathsByUserId(int userId);

    int deleteById(int userId);

    
}
