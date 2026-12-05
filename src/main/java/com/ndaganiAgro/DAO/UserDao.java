package com.ndaganiAgro.DAO;

import com.ndaganiAgro.Model.User;
import com.ndaganiAgro.DBConnection.DatabaseConnection;
import java.sql.SQLException;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class UserDao {
    public  boolean createUser(User user){
        String sql = "INSERT INTO users (username, password_hash, role) VALUES (?, ?, ?);";
        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)){
                pstmt.setString(0, user.getUsername());
                pstmt.setString(1, user.get)
        // to implemte the body
    }catch (SQLException e){
        e.getMessage();
    }

    }
    public void getUser(){}
    public void deleteUser(){}
    public  void updateUser(){}
}
