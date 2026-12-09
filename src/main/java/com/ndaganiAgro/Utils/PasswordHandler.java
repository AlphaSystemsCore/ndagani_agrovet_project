package com.ndaganiAgro.Utils;

import org.mindrot.jbcrypt.BCrypt;

public class  PasswordHandler {
    public static String hashPassword(String plainPassword){
        return  BCrypt.hashpw(plainPassword, BCrypt.gensalt(12));
    }

    public static boolean checkPassword(String plainText, String hashedPassword){
        return  BCrypt.checkpw(plainText, hashedPassword);
    }


  
    
}
