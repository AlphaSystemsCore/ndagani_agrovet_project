package com.ndaganiAgro.DBConnection;

import java.sql.DriverManager;
import java.sql.Connection;
import java.sql.SQLException;

public class DatabaseConnection {
    private static String URL = "jdbc:mysql://localhost:3306/ndagani_pos";
    private static String USER = "root";
    private static String PASSWORD = "12344321a.";
   
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    
   }

    
}
