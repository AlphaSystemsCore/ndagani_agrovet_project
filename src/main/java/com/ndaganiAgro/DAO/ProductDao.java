package com.ndaganiAgro.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.ndaganiAgro.DBConnection.DatabaseConnection;
import com.ndaganiAgro.Model.Product;

public class ProductDao {

    public boolean createProduct(Product product) {
        String sql = """
                INSERT INTO products
                (name, category, unit_price, stock, reorder_level)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, product.getName());
            stmt.setString(2, product.getCategory());
            stmt.setBigDecimal(3, product.getUnitPrice());
            stmt.setInt(4, product.getStock());
            stmt.setInt(5, product.getReorderLevel());

            return stmt.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    
    public  Product getProductById(int productId){
        String sql = "SELECT * FROM products WHERE product_id = ?";
        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)){
                pstmt.setInt(1, productId);

                ResultSet rs = pstmt.executeQuery();
                if(rs.next()){
                    return  new Product(
                        rs.getInt("product_id"), rs.getString("name"), rs.getString("category"), rs.getBigDecimal("unit_price"), rs.getInt("stock"), rs.getInt("reorder_level"));
                }
            }catch (SQLException e){
                System.out.println(e.getMessage());
            }
            return  null;
    }
    public  void updateProductPrice(){}
    public  void deleteProduct(){}
    public void getAllProducts(){}
    public void getProductByName(){}


    
}
