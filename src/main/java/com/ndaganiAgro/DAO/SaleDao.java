package com.ndaganiAgro.DAO;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

public class SaleDao {

    public record SaleItemInput(int productId, int quantity, BigDecimal lineTotal) {}

    public int createSale(
            Connection conn,
            int userId,
            String paymentMethod,
            String mpesaCode,
            BigDecimal total,
            List<SaleItemInput> items
    ) throws SQLException {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Sale must contain at least one item.");
        }

        String insertSaleSql = """
            INSERT INTO sale (user_id, sale_time, payment_method, mpesa_code, total)
            VALUES (?, ?, ?, ?, ?)
            """;

        String insertItemSql = """
            INSERT INTO sale_item (sale_id, product_id, quantity, line_total)
            VALUES (?, ?, ?, ?)
            """;

        String updateStockSql = """
            UPDATE products
            SET stock = stock - ?
            WHERE product_id = ? AND stock >= ?
            """;

        boolean previousAutoCommit = conn.getAutoCommit();
        conn.setAutoCommit(false);

        try {
            int saleId;
            try (PreparedStatement ps = conn.prepareStatement(insertSaleSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, userId);
                ps.setTimestamp(2, Timestamp.from(Instant.now()));
                ps.setString(3, paymentMethod);
                ps.setString(4, mpesaCode); // null for cash
                ps.setBigDecimal(5, total);
                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("Failed to retrieve generated sale_id.");
                    }
                    saleId = keys.getInt(1);
                }
            }

            try (PreparedStatement itemPs = conn.prepareStatement(insertItemSql);
                 PreparedStatement stockPs = conn.prepareStatement(updateStockSql)) {

                for (SaleItemInput item : items) {
                    if (item.quantity() <= 0) {
                        throw new IllegalArgumentException("Quantity must be positive.");
                    }

                    stockPs.setInt(1, item.quantity());
                    stockPs.setInt(2, item.productId());
                    stockPs.setInt(3, item.quantity());
                    if (stockPs.executeUpdate() == 0) {
                        throw new SQLException("Insufficient stock for product_id=" + item.productId());
                    }

                    itemPs.setInt(1, saleId);
                    itemPs.setInt(2, item.productId());
                    itemPs.setInt(3, item.quantity());
                    itemPs.setBigDecimal(4, item.lineTotal());
                    itemPs.addBatch();
                }

                itemPs.executeBatch();
            }

            conn.commit();
            return saleId;
        } catch (SQLException | RuntimeException e) {
            try {
                conn.rollback();
            } catch (SQLException suppressed) {
                e.addSuppressed(suppressed);
            }
            throw e;
        } finally {
            conn.setAutoCommit(previousAutoCommit);
        }
    }
}
