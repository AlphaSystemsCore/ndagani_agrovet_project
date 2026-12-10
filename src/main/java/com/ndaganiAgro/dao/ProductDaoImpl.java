package com.ndaganiAgro.dao;

import com.ndaganiAgro.model.Product;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

// TASK 1(b): PreparedStatement everywhere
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

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM products WHERE product_id = ?";
        try (Connection c = DatabaseConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (Exception e) { throw new RuntimeException(e); }
    }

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