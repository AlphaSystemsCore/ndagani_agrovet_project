package com.ndaganiAgro.dao;

import com.ndaganiAgro.model.Product;
import java.math.BigDecimal;
import java.util.List;

public interface ProductDao {
    List<Product> findAll();
    List<Product> search(String namePart);
    Product findById(int id);
    boolean insert(Product p);
    boolean update(Product p);
    boolean delete(int id);
    boolean updatePriceByName(String name, BigDecimal newPrice);   // used by Task 6(b)
}