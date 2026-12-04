package com.ndaganiAgro;

import  com.ndaganiAgro.DAO.DBSetup;
import com.ndaganiAgro.Utils.PasswordHandler;;
public class Main {
    public static void main(String [] args){
        System.out.println("Program started");
        // DBSetup dbSetup = new DBSetup();
        // dbSetup.createTables("src/main/resources/schema.sql");
        System.out.println(PasswordHandler.hashPassword("thisismyfakepassword"));
        System.out.println(PasswordHandler.checkPassword("thisismyfakepassword", "$2a$12$wxK1F7hF.jb1TcdwhH6oSOLL00MTjvEzefpauF2cfE0/x0KBqq/uO"));

    }
    
    
}
