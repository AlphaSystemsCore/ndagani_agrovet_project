package com.ndaganiAgro;

import  com.ndaganiAgro.DAO.DBSetup;
import com.ndaganiAgro.Utils.PasswordHandler;
import  com.ndaganiAgro.DAO.UserDao;
import com.ndaganiAgro.Model.Role;
import com.ndaganiAgro.Model.User;

public class Main {
    public static void main(String [] args){
        System.out.println("Program started");
        UserDao userdao = new UserDao();
        User user = new User("Bram Cohen", "bram1234.",Role.ADMIN );
        System.out.println(userdao.createUser(user));

        

    }
    
    
}
