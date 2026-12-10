package com.ndaganiAgro.model;

import java.io.Serializable;
import java.math.BigDecimal;

// TASK 6(a): immutable, Serializable
public final class PriceUpdate implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String productName;
    private final BigDecimal newUnitPrice;

    public PriceUpdate(String productName, BigDecimal newUnitPrice) {
        this.productName = productName;
        this.newUnitPrice = newUnitPrice;
    }
    public String getProductName()    { return productName; }
    public BigDecimal getNewUnitPrice() { return newUnitPrice; }
}