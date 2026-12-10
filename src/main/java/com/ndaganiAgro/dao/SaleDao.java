package com.ndaganiAgro.dao;

import com.ndaganiAgro.model.Sale;
import java.time.LocalDate;
import java.util.Map;

public interface SaleDao {
    /** TASK 1(c): insert sale + sale_items + reduce stock in ONE transaction */
    int saveSale(Sale sale);

    /** TASK 5(c) and 6(b): per-product quantity and amount for a given day */
    Map<String, double[]> dailyReport(LocalDate date);

    /** TASK 6(b): total for a day */
    double dailyTotal(LocalDate date);
}