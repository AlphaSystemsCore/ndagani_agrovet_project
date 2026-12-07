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

     public Product(int productId, String name, String category, BigDecimal unitPrice, int stock, int reorderLevel){
        this.productId = productId;
        this.name = name;
        this.category = category;
        this.unitPrice = unitPrice;
        this.stock = stock;
        this.reorderLevel = reorderLevel;
    }



    public void setName(String name){
        this.name = name;
    }
    public void setCategory(String category){
        this.category = category;
    }
    public  void setUnitPrice(BigDecimal unitPrice){
        this.unitPrice = unitPrice;
    }
    public  void setStock(int stock){
        this.stock = stock;
    }
    public  void setReorderLevel(int reorderLevel){
        this.reorderLevel = reorderLevel;
    }
    public  String getName(){
        return  this.name;
    }
    public String getCategory(){
        return  this.category;
    }
    public BigDecimal getUnitPrice(){
        return  this.unitPrice;
    }
    public  int getStock(){
        return  this.stock;
    }
    public int getReorderLevel(){
        return  this.reorderLevel;
    }
    public int getProductId(){
        return  this.productId;
    }
}
