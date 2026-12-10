package com.ndaganiAgro.model;

import java.math.BigDecimal;

public class SaleItem {
    private final int productId;
    private final String productName;   // display only
    private final int quantity;
    private final BigDecimal unitPrice;
    private final BigDecimal lineTotal;

    public SaleItem(int productId, String productName, int quantity,
                    BigDecimal unitPrice, BigDecimal lineTotal) {
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.lineTotal = lineTotal;
    }
    public int getProductId()       { return productId; }
    public String getProductName()  { return productName; }
    public int getQuantity()        { return quantity; }
    public BigDecimal getUnitPrice(){ return unitPrice; }
    public BigDecimal getLineTotal(){ return lineTotal; }
}