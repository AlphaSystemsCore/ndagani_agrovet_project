package com.ndaganiAgro.dao;

import com.ndaganiAgro.model.Sale;
import com.ndaganiAgro.model.SaleItem;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * JDBC implementation of {@link SaleDao} for persisting sales transactions and generating sales reports.
 * <p>
 * Handles atomic multi-table sale creation across {@code sales}, {@code sale_items}, and
 * {@code products}, as well as daily revenue summaries using {@link DatabaseConnection}.
 * </p>
 */
public class SaleDaoImpl implements SaleDao {

    /**
     * Persists a complete sale transaction, records its line items, and deducts purchased stock.
     * <p>
     * Executes within a manual JDBC transaction: inserts the parent {@link Sale} header,
     * inserts each {@link SaleItem}, and decrements product stock only when sufficient inventory
     * is available ({@code stock >= quantity}). Rolls back all changes if any step fails.
     * </p>
     *
     * @param sale the {@link Sale} object containing transaction metadata, total amount, and line items
     * @return the auto-generated primary key {@code sale_id} of the persisted sale
     * @throws RuntimeException if stock is insufficient, no generated key is returned, or a database error occurs
     */
    @Override
    public int saveSale(Sale sale) {
        Connection c = null;
        try {
            c = DatabaseConnection.get();
            c.setAutoCommit(false);   

            String sqlSale = "INSERT INTO sales (user_id, sale_time, payment_method, mpesa_code, total) VALUES (?,?,?,?,?)";
            int saleId;
            try (PreparedStatement ps = c.prepareStatement(sqlSale, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, sale.getUserId());
                ps.setTimestamp(2, Timestamp.valueOf(sale.getSaleTime()));
                ps.setString(3, sale.getPaymentMethod());
                ps.setString(4, sale.getMpesaCode());
                ps.setBigDecimal(5, sale.getTotal());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) throw new SQLException("No generated sale_id");
                    saleId = keys.getInt(1);
                }
            }

            String sqlItem    = "INSERT INTO sale_items (sale_id, product_id, quantity, line_total) VALUES (?,?,?,?)";
            String sqlStock   = "UPDATE products SET stock = stock - ? WHERE product_id = ? AND stock >= ?";
            try (PreparedStatement itemPs  = c.prepareStatement(sqlItem);
                 PreparedStatement stockPs = c.prepareStatement(sqlStock)) {

                for (SaleItem it : sale.getItems()) {
                    itemPs.setInt(1, saleId);
                    itemPs.setInt(2, it.getProductId());
                    itemPs.setInt(3, it.getQuantity());
                    itemPs.setBigDecimal(4, it.getLineTotal());
                    itemPs.executeUpdate();

                    stockPs.setInt(1, it.getQuantity());
                    stockPs.setInt(2, it.getProductId());
                    stockPs.setInt(3, it.getQuantity());
                    int rows = stockPs.executeUpdate();
                    if (rows == 0) {
                        throw new SQLException("Insufficient stock for product " + it.getProductId());
                    }
                }
            }

            c.commit();
            return saleId;

        } catch (Exception e) {
            if (c != null) {
                try { c.rollback(); }              
                catch (SQLException ignored) {}
            }
            throw new RuntimeException("saveSale rolled back: " + e.getMessage(), e);

        } finally {
            if (c != null) {
                try { c.setAutoCommit(true); c.close(); }
                catch (SQLException ignored) {}
            }
        }
    }

    /**
     * Generates an itemized daily sales breakdown grouped by product name for a given date.
     *
     * @param date the {@link LocalDate} to query sales for
     * @return a {@link Map} ordered by product name, where each key is a product name and each
     *         value is a two-element {@code double[]} containing {@code [totalQuantitySold, totalRevenue]}
     * @throws RuntimeException if a database access error occurs
     */
    @Override
    public Map<String, double[]> dailyReport(LocalDate date) {
        String sql =
            "SELECT p.name, SUM(si.quantity) AS qty, SUM(si.line_total) AS amount " +
            "FROM sales s JOIN sale_items si ON s.sale_id = si.sale_id " +
            "JOIN products p ON p.product_id = si.product_id " +
            "WHERE DATE(s.sale_time) = ? GROUP BY p.name ORDER BY p.name";
        Map<String, double[]> out = new LinkedHashMap<>();
        try (Connection c = DatabaseConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.put(rs.getString("name"),
                            new double[]{ rs.getDouble("qty"), rs.getDouble("amount") });
                }
            }
        } catch (Exception e) { throw new RuntimeException(e); }
        return out;
    }

    /**
     * Calculates the total sales revenue generated across all transactions on a specific date.
     *
     * @param date the {@link LocalDate} to summarize revenue for
     * @return the total sales amount for the given date, or {@code 0.0} if no sales were recorded
     * @throws RuntimeException if a database access error occurs
     */
    @Override
    public double dailyTotal(LocalDate date) {
        String sql = "SELECT COALESCE(SUM(total),0) FROM sales WHERE DATE(sale_time) = ?";
        try (Connection c = DatabaseConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0.0;
            }
        } catch (Exception e) { throw new RuntimeException(e); }
    }
}
