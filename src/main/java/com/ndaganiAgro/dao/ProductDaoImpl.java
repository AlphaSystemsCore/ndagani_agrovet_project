package com.ndaganiAgro.dao;

import com.ndaganiAgro.model.Product;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of {@link ProductDao} for managing product records in the database.
 * <p>
 * Provides CRUD operations, name-based product search, and unit price updates against
 * the {@code products} table using {@link DatabaseConnection}.
 * </p>
 */
public class ProductDaoImpl implements ProductDao {

    private Product map(ResultSet rs) throws Exception {
        return new Product(
            rs.getInt("product_id"),
            rs.getString("name"),
            rs.getString("category"),
            rs.getBigDecimal("unit_price"),
            rs.getInt("stock"),
            rs.getInt("reorder_level"));
    }

    /**
     * Retrieves all products from the database ordered alphabetically by name.
     *
     * @return a {@link List} of all {@link Product} records, or an empty list if none exist
     * @throws RuntimeException if a database access error occurs
     */
    @Override
    public List<Product> findAll() {
        String sql = "SELECT * FROM products ORDER BY name";
        List<Product> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.get();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (Exception e) { throw new RuntimeException(e); }
        return list;
    }

    /**
     * Searches for products whose names contain the specified substring, ordered by name.
     *
     * @param namePart the partial product name to match using a SQL {@code LIKE} query
     * @return a {@link List} of matching {@link Product} records
     * @throws RuntimeException if a database access error occurs
     */
    @Override
    public List<Product> search(String namePart) {
        String sql = "SELECT * FROM products WHERE name LIKE ? ORDER BY name";
        List<Product> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + namePart + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (Exception e) { throw new RuntimeException(e); }
        return list;
    }

    /**
     * Retrieves a single product by its unique database ID.
     *
     * @param id the primary key {@code product_id} of the product
     * @return the matching {@link Product} instance, or {@code null} if not found
     * @throws RuntimeException if a database access error occurs
     */
    @Override
    public Product findById(int id) {
        String sql = "SELECT * FROM products WHERE product_id = ?";
        try (Connection c = DatabaseConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (Exception e) { throw new RuntimeException(e); }
        return null;
    }

    /**
     * Inserts a new product record into the {@code products} table.
     *
     * @param p the {@link Product} entity containing name, category, unit price, stock, and reorder level
     * @return {@code true} if the product was inserted successfully; {@code false} otherwise
     * @throws RuntimeException if a database access error occurs
     */
    @Override
    public boolean insert(Product p) {
        String sql = "INSERT INTO products (name, category, unit_price, stock, reorder_level) VALUES (?,?,?,?,?)";
        try (Connection c = DatabaseConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setString(2, p.getCategory());
            ps.setBigDecimal(3, p.getUnitPrice());
            ps.setInt(4, p.getStock());
            ps.setInt(5, p.getReorderLevel());
            return ps.executeUpdate() == 1;
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    /**
     * Updates all editable fields of an existing product record identified by its ID.
     *
     * @param p the {@link Product} entity containing updated values and the target {@code productId}
     * @return {@code true} if the product record was updated; {@code false} if no matching ID was found
     * @throws RuntimeException if a database access error occurs
     */
    @Override
    public boolean update(Product p) {
        String sql = "UPDATE products SET name=?, category=?, unit_price=?, stock=?, reorder_level=? WHERE product_id=?";
        try (Connection c = DatabaseConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setString(2, p.getCategory());
            ps.setBigDecimal(3, p.getUnitPrice());
            ps.setInt(4, p.getStock());
            ps.setInt(5, p.getReorderLevel());
            ps.setInt(6, p.getProductId());
            return ps.executeUpdate() == 1;
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    /**
     * Deletes a product record from the database by its unique ID.
     *
     * @param id the primary key {@code product_id} of the product to delete
     * @return {@code true} if the product was deleted; {@code false} if no matching ID was found
     * @throws RuntimeException if a database access error occurs
     */
    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM products WHERE product_id = ?";
        try (Connection c = DatabaseConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    /**
     * Updates the unit price of a product matching the exact given product name.
     *
     * @param name     the exact name of the product to update
     * @param newPrice the new {@link BigDecimal} unit price to apply
     * @return {@code true} if the price was updated; {@code false} if no product matched the name
     * @throws RuntimeException if a database access error occurs
     */
    @Override
    public boolean updatePriceByName(String name, BigDecimal newPrice) {
        String sql = "UPDATE products SET unit_price = ? WHERE name = ?";
        try (Connection c = DatabaseConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setBigDecimal(1, newPrice);
            ps.setString(2, name);
            return ps.executeUpdate() == 1;
        } catch (Exception e) { throw new RuntimeException(e); }
    }
}
