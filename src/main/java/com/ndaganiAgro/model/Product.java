package com.ndaganiAgro.model;

import java.math.BigDecimal;

public class Product {
    private final int productId;
    private final String name;
    private final String category;
    private final BigDecimal unitPrice;
    private final int stock;
    private final int reorderLevel;

    public Product(int productId, String name, String category,
                   BigDecimal unitPrice, int stock, int reorderLevel) {
        this.productId = productId;
        this.name = name;
        this.category = category;
        this.unitPrice = unitPrice;
        this.stock = stock;
        this.reorderLevel = reorderLevel;
    }
    public int getProductId()      { return productId; }
    public String getName()        { return name; }
    public String getCategory()    { return category; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public int getStock()          { return stock; }
    public int getReorderLevel()   { return reorderLevel; }
}