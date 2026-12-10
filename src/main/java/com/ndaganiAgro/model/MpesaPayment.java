package com.ndaganiAgro.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class MpesaPayment extends Payment {
    private final String code;

    public MpesaPayment(String code) {
        if (code == null || code.length() != 10) {
            throw new IllegalArgumentException("M-Pesa code must be exactly 10 characters");
        }
        this.code = code;
    }

    @Override
    public Receipt process(double amount) {
        return new Receipt("MPESA",
                BigDecimal.valueOf(amount),
                BigDecimal.ZERO,
                code,
                LocalDateTime.now());
    }
}