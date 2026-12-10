package com.ndaganiAgro.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class Sale {
    private final int saleId;               // 0 until saved
    private final int userId;
    private final LocalDateTime saleTime;
    private final String paymentMethod;     // "CASH" or "MPESA"
    private final String mpesaCode;         // may be null
    private final BigDecimal total;
    private final List<SaleItem> items;

    public Sale(int saleId, int userId, LocalDateTime saleTime,
                String paymentMethod, String mpesaCode,
                BigDecimal total, List<SaleItem> items) {
        this.saleId = saleId;
        this.userId = userId;
        this.saleTime = saleTime;
        this.paymentMethod = paymentMethod;
        this.mpesaCode = mpesaCode;
        this.total = total;
        this.items = items;
    }
    public int getSaleId()             { return saleId; }
    public int getUserId()             { return userId; }
    public LocalDateTime getSaleTime() { return saleTime; }
    public String getPaymentMethod()   { return paymentMethod; }
    public String getMpesaCode()       { return mpesaCode; }
    public BigDecimal getTotal()       { return total; }
    public List<SaleItem> getItems()   { return items; }
}