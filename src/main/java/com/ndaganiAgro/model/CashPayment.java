package com.ndaganiAgro.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// TASK 4: CashPayment computes change
public class CashPayment extends Payment {
    private final double cashTendered;

    public CashPayment(double cashTendered) { this.cashTendered = cashTendered; }

    @Override
    public Receipt process(double amount) {
        if (cashTendered < amount) {
            throw new IllegalArgumentException("Cash tendered is less than total");
        }
        double change = cashTendered - amount;
        return new Receipt("CASH",
                BigDecimal.valueOf(cashTendered),
                BigDecimal.valueOf(change),
                null,
                LocalDateTime.now());
    }
}