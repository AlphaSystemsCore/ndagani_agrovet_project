package com.ndaganiAgro.Model;

import java.math.BigDecimal;
public class Product {
    private int productId;
    private String name;
    private String category;
    private BigDecimal unitPrice;
    private int stock;
    private  int reorderLevel;

    public Product(String name, String category, BigDecimal unitPrice, int stock, int reorderLevel){
        this.name = name;
        this.category = category;
        this.unitPrice = unitPrice;
        this.stock = stock;
        this.reorderLevel = reorderLevel;
    }

}
