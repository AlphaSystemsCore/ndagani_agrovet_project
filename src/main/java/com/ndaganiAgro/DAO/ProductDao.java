package com.ndaganiAgro.DAO;

import java.sql.Connection;
import java.sql.SQLException;
import  java.sql.PreparedStatement;

import  com.ndaganiAgro.Model.Product;
import com.ndaganiAgro.DBConnection.DatabaseConnection;

public class ProductDao {

    public  boolean createProduct(Product product){
        String sql = """
                INSERT INTO products 
                (name, category, unit_price, stock, reorder_level) 
                VALUES(?, ?, ?, ?, ?);
        """;
        try(Connection conn = DatabaseConnection.getConnection();
    PreparedStatement cursor = conn.prepareStatement(sql)){
        cursor.setString(1, product.getName());
        cursor.setString(2, product.getCategory());
        cursor.setBigDecimal(3, product.getUnitPrice());
        cursor.setInt(4, product.getStock());
        cursor.setInt(5, product.getReorderLevel());

        int updatedRows = cursor.executeUpdate();
        return  updatedRows > 1; 

    }catch (SQLException e){
        e.getMessage();
    }
    return false;
    }
    public  void getProductById(){}
    public  void updateProductPrice(){}
    public  void deleteProduct(){}
    public void getAllProducts(){}
    public void getProductByName(){}


    
}
