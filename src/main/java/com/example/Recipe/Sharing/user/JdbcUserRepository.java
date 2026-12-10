package com.example.Recipe.Sharing.user;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository 
public class JdbcUserRepository implements UserRepository {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    // menyimpan data user baru sekalian mencegah sql injection
    @Override
    public void save(User user){
        String sql = "INSERT INTO users (username, email, password_hash, role) VALUES (?, ?, ?, ?)";
        jdbcTemplate.update(sql, user.getUsername(), user.getEmail(), user.getPassword_hash(), user.getRole());
    }

    // mencari 1 user by email
    @Override
    public Optional<User> findByEmail(String email) {
        String sql = "SELECT * FROM users WHERE email = ?";
        List<User> results = jdbcTemplate.query(sql, this::mapRowToUser, email);
        if (results.size() == 0) {
            return Optional.empty();
        }else{
            return Optional.of(results.get(0));
        }
    }
    
    // mapTowToUser = mengubah 1 baris hasil query menjadi objek user
    private User mapRowToUser(ResultSet resultSet, int rowNum) throws SQLException {
        return new User(
            resultSet.getInt("id"),
            resultSet.getString("username"),
            resultSet.getString("email"),
            resultSet.getString("password_hash"),
            resultSet.getString("role")
        );
    }

    // memeriksa apakah email sudah ada di tabel users
    @Override
    public boolean existByEmail(String email) {
        String sql = "SELECT EXISTS(SELECT 1 from users WHERE email = ?)";
        Boolean exists = jdbcTemplate.queryForObject(sql, Boolean.class, email);
        return Boolean.TRUE.equals(exists);
    }

    // apakah username sudah ada di tabel users
    @Override
    public boolean existByUsername(String username) {
        String sql = "SELECT EXISTS(SELECT 1 from users WHERE username = ?)";
        Boolean exists = jdbcTemplate.queryForObject(sql, Boolean.class, username);
        return Boolean.TRUE.equals(exists);
    }
    
}
