package com.ndaganiAgro.DAO;

import com.ndaganiAgro.Model.User;
import com.ndaganiAgro.DBConnection.DatabaseConnection;
import java.sql.SQLException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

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
    // gettting user by their id 
    public User getUserById(int user_Id){
        String sql = "SELECT * FROM users WHERE user_id = ?";
        try(Connection conn = DatabaseConnection.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql)){
            pstmt.setInt(1, user_Id);

            try(ResultSet rs = pstmt.executeQuery()){
                if(rs.next()){
                    int userId = rs.getInt("user_id");
                    String username = rs.getString("username");
                    String hashedPassword = rs.getString("password_hash");
                    String roleStr = rs.getString("role");
                    Role role = (roleStr != null ) ? Role.valueOf(roleStr.trim().toUpperCase()) : null;

                    return  new User(userId, username, hashedPassword, role);
                }
        }
        } catch (SQLException e){
            System.out.println(e.getMessage());
           
        }
         return  null;
    }
        // gettting user by their id 
    public User getUserById(int user_Id){
        String sql = "SELECT * FROM users WHERE user_id = ?";
        try(Connection conn = DatabaseConnection.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql)){
            pstmt.setInt(1, user_Id);

            try(ResultSet rs = pstmt.executeQuery()){
                if(rs.next()){
                    int userId = rs.getInt("user_id");
                    String username = rs.getString("username");
                    String hashedPassword = rs.getString("password_hash");
                    String roleStr = rs.getString("role");
                    Role role = (roleStr != null ) ? Role.valueOf(roleStr.trim().toUpperCase()) : null;

                    return  new User(userId, username, hashedPassword, role);
                }
        }
        } catch (SQLException e){
            System.out.println(e.getMessage());
           
        }
         return  null;
    }
        // gettting user by their id 
    
    public User getUserByName(String username){
        String sql = "SELECT * FROM users WHERE username = ?";
        try(Connection conn = DatabaseConnection.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql)){
            pstmt.setString(1, username);

            try(ResultSet rs = pstmt.executeQuery()){
                if(rs.next()){
                    int userId = rs.getInt("user_id");
                    String userName = rs.getString("username");
                    String hashedPassword = rs.getString("password_hash");
                    String roleStr = rs.getString("role");
                    Role role = (roleStr != null ) ? Role.valueOf(roleStr.trim().toUpperCase()) : null;

                    return  new User(userId, userName, hashedPassword, role);
                }
        }
        } catch (SQLException e){
            System.out.println(e.getMessage());
           
        }
         return  null;
    }


    public boolean deleteUser(int userId){
        String sql = "DELETE FROM users WHERE user_id = ?";
        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)){
                pstmt.setInt(1, userId);
                
                int affectedRow = pstmt.executeUpdate();
                if (affectedRow > 1){
                    return  true;
                }
        }catch ( SQLException e){
            System.out.println(e.getMessage());
        }
        return  false;

    }
    public  void updateUser(){}
}
