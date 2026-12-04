package com.ndaganiAgro.Model;

import com.ndaganiAgro.Model.Role;
import com.ndaganiAgro.Utils.PasswordHandler;

public class User {
    private int user_id;
    private String username;
    private String password;
    private Role role;

    // used during registration
    public User(String username, String password, Role role){
        this.username = username;
        this.password = PasswordHandler.hashPassword(password);
        this.role = role;

    }

    // used during retriving uses data
    public User(int user_id, String username, String password, Role role){
        this.user_id = user_id;
        this.username = username;
        this.password = password;
        this.role = role;
    }
        
    
    
}
