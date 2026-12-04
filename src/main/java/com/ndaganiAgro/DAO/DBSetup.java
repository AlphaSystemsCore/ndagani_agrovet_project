package com.ndaganiAgro.DAO;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.nio.file.Files;
import java.nio.file.Path;


import com.ndaganiAgro.DBConnection.DatabaseConnection;

public class DBSetup {
    public  String  createTables(String filePath){
      try (Connection conn = DatabaseConnection.getConnection();
            Statement stmt = conn.createStatement()){

                try{
                    String sql = Files.readString(Path.of(filePath));
                    String [] queries = sql.split(";");
                    for (String query: queries){
                    String trimmedQuery = query.trim();
                    System.out.println(query);
                    if (!trimmedQuery.isEmpty()){
                        stmt.execute(trimmedQuery);
                    }
                }
            }catch (Exception e){
                return  e.getMessage();
            }
                
            return "Table created successfully.";
        
      } catch (SQLException e) {
        return  "An Error occured: " + e.getMessage();
      }
}
}