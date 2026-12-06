package com.ndaganiAgro.DAO;

import com.ndaganiAgro.Model.User;
import com.ndaganiAgro.DBConnection.DatabaseConnection;
import java.sql.SQLException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import com.ndaganiAgro.Model.Role;

public class UserDao {
    // create user
    public  boolean createUser(User user){

        String sql = "INSERT INTO users (username, password_hash, role) VALUES (?, ?, ?);";
        
        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)){
                pstmt.setString(1, user.getUsername());
                pstmt.setString(2, user.getHashedPassword());
                pstmt.setString(3, user.getRole().name());

                int rowUpdate = pstmt.executeUpdate();
                return  rowUpdate > 0;
        // to implemte the body
    }catch (SQLException e){
        System.out.println(e.getMessage());
        return  false;
    }

    }
    public void getUser(){}
    public void deleteUser(){}
    public  void updateUser(){}
}
