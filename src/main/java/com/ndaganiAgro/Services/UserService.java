package com.ndaganiAgro.Services;

import com.ndaganiAgro.Model.Role;
import com.ndaganiAgro.Model.User;

import java.sql.SQLException;

import com.ndaganiAgro.DAO.UserDao;
import com.ndaganiAgro.Utils.PasswordHandler;

public class UserService {
    public boolean registerUser(String name, String password){
        if(name.trim().isBlank() || password.isBlank()){
            throw new IllegalArgumentException("Enter name or password");
        }else{
            
                User user = new User(name, password, Role.CASHIER);
                if(user == null){
                    throw new IllegalArgumentException("Username or password is invalid");
                }
                UserDao userdao = new UserDao();
                    return userdao.createUser(user);

         
            }
    }

    public int loginUser(String username, String password, Role role){
        if(username.isBlank() || password.isBlank() || role.name().isBlank()){
            throw new IllegalArgumentException("User fields can not be empty");
        }else{
          
                UserDao userDao = new UserDao();
                User user = userDao.getUserByUsername(username);
                if (PasswordHandler.checkPassword(password, user.getHashedPassword())){
                    return user.getUserId();

                }
           
            return  0;
        }
    }

}
