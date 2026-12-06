package com.ndaganiAgro;

import javax.sound.midi.SysexMessage;

import  com.ndaganiAgro.DAO.DBSetup;
import com.ndaganiAgro.Utils.PasswordHandler;
import  com.ndaganiAgro.DAO.UserDao;
import com.ndaganiAgro.Model.Role;
import com.ndaganiAgro.Model.User;

public class Main {
    public static void main(String [] args){
        System.out.println("Program started");
        UserDao userdao = new UserDao();
        // User user = new User("Abdi Sharkur", "abdi1234.", Role.ADMIN);
        // Boolean isCreated = userdao.createUser(user);  
        // System.out.println("IS user created: " + isCreated);
        User user = userdao.getUserById(4);
        if (user != null){
            System.out.println("Username: " + user.getUsername());

        }
        // getUserByName()
        User user1 = userdao.getUserByName("Abdi sharkur");
        System.out.println(user1.getUsername());
        // mvn javafx:run 

    }
    
    
}
