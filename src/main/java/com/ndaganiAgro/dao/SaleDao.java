package com.ndaganiAgro.dao;

import com.ndaganiAgro.model.Sale;
import java.time.LocalDate;
import java.util.Map;

public interface SaleDao {
    int saveSale(Sale sale);

    Map<String, double[]> dailyReport(LocalDate date);

    double dailyTotal(LocalDate date);
}