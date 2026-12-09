package com.ndaganiAgro.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;

import com.ndaganiAgro.DBConnection.DatabaseConnection;
import com.ndaganiAgro.Model.Sale;
import com.ndaganiAgro.Model.SaleItem;

public class SaleDao {

    public boolean createSale(Sale sale, List<SaleItem> items) {
        String createSaleSql = "INSERT INTO sale (user_id, sale_time, payment_method, mpesa_code, total) VALUES (?, ?, ?, ?, ?)";
        String createSaleItemSql = "INSERT INTO sale_item (sale_id, product_id, quantity, line_total) VALUES (?, ?, ?, ?)";
        String updateStockSql = "UPDATE products SET stock = stock - ? WHERE product_id = ? AND stock >= ?";

        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            int saleId = -1;

            try (PreparedStatement saleStmt = conn.prepareStatement(createSaleSql, Statement.RETURN_GENERATED_KEYS)) {
                saleStmt.setInt(1, sale.getUserId());
                saleStmt.setTimestamp(2, Timestamp.valueOf(sale.getSaleTime()));
                saleStmt.setString(3, sale.getPaymentMethod());
                saleStmt.setString(4, sale.getMpesaCode());
                saleStmt.setBigDecimal(5, sale.getTotal());
                saleStmt.executeUpdate();

                try (ResultSet rs = saleStmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        saleId = rs.getInt(1);
                    }
                }
            }

            if (saleId == -1) {
                conn.rollback();
                return false;
            }

            try (PreparedStatement itemStmt = conn.prepareStatement(createSaleItemSql);
                 PreparedStatement stockStmt = conn.prepareStatement(updateStockSql)) {

                for (SaleItem item : items) {
                    stockStmt.setInt(1, item.getQuantity());
                    stockStmt.setInt(2, item.getProductId());
                    stockStmt.setInt(3, item.getQuantity());

                    if (stockStmt.executeUpdate() == 0) {
                        conn.rollback();
                        return false;
                    }

                    itemStmt.setInt(1, saleId);
                    itemStmt.setInt(2, item.getProductId());
                    itemStmt.setInt(3, item.getQuantity());
                    itemStmt.setBigDecimal(4, item.getLineTotal());
                    itemStmt.executeUpdate();
                }
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return false;

        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
