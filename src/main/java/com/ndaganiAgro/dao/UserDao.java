package com.ndaganiAgro.dao;

import com.ndaganiAgro.model.User;

public interface UserDao {
    User findByUsername(String username);                       // PreparedStatement
    boolean insert(User user);                                  // PreparedStatement
    boolean updatePasswordHash(int userId, String newHash);     // for DBSetup seeding
}