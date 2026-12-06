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
        User user = new User("Abdi Sharkur", "abdi1234.", Role.ADMIN);
        Boolean isCreated = userdao.createUser(user);  
        System.out.println("IS user created: " + isCreated)    ;
        
        

    }
    
    
}
