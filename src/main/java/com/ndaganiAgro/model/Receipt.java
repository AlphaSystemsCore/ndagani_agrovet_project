package com.ndaganiAgro.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// TASK 4: immutable — all fields final, no setters, defensive copies not needed for primitives
public final class Receipt {
    private final String method;
    private final BigDecimal amountPaid;
    private final BigDecimal changeGiven;
    private final String mpesaCode;
    private final LocalDateTime issuedAt;

    public Receipt(String method, BigDecimal amountPaid,
                   BigDecimal changeGiven, String mpesaCode, LocalDateTime issuedAt) {
        this.method = method;
        this.amountPaid = amountPaid;
        this.changeGiven = changeGiven;
        this.mpesaCode = mpesaCode;
        this.issuedAt = issuedAt;
    }
    public String getMethod()            { return method; }
    public BigDecimal getAmountPaid()    { return amountPaid; }
    public BigDecimal getChangeGiven()   { return changeGiven; }
    public String getMpesaCode()         { return mpesaCode; }
    public LocalDateTime getIssuedAt()   { return issuedAt; }
}