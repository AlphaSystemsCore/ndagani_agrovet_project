package com.ndaganiAgro.dao;

import com.ndaganiAgro.model.User;

public interface UserDao {
    User findByUsername(String username);                       
    boolean insert(User user);                                  
    boolean updatePasswordHash(int userId, String newHash);     
}