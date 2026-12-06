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
    public User(int user_id, String username, String hashedPassword, Role role){
        this.user_id = user_id;
        this.username = username;
        this.password = hashedPassword;
        this.role = role;
    }

    public String getUsername(){
        return  this.username;
    }
    public int getUserId(){
        return this.user_id;
    }
    public String getHashedPassword(){
        return this.password;
    }
    public Role getRole(){
        return this.role;
    }

    // TO CONSIDER THIS LATER
    public void setPassword(String plainText){
        this.password = PasswordHandler.hashPassword(plainText);
    }
    public void setUserName(String username){
        this.username = username;
    }
    public  void setRole(Role role){
        this.role = role;

    }
        
    
    
}
