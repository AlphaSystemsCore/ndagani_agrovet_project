package com.ndaganiAgro.Services;

import com.ndaganiAgro.Model.Role;
import com.ndaganiAgro.Model.User;

import java.sql.SQLException;

import com.ndaganiAgro.DAO.UserDao;

public class UserService {
    public boolean registerUser(String name, String password){
        if(name.trim().isBlank() || password.isBlank()){
            throw new IllegalArgumentException("Enter name or password");
        }else{
            
                User user = new User(name, password, Role.CASHIER);
                UserDao userdao = new UserDao();
                    return userdao.createUser(user);

         
            }
    }

}
