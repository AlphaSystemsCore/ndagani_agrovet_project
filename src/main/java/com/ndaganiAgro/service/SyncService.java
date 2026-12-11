package com.ndaganiAgro.service;

import java.rmi.registry.LocateRegistry;
import java.time.LocalDate;
import java.util.List;

import com.ndaganiAgro.dao.ProductDao;
import com.ndaganiAgro.dao.ProductDaoImpl;
import com.ndaganiAgro.dao.SaleDao;
import com.ndaganiAgro.dao.SaleDaoImpl;
import com.ndaganiAgro.model.PriceUpdate;
import com.ndaganiAgro.rmi.HeadOfficeService;

/**
 * Syncs local branch prices and daily sales totals with the head office server over RMI.
 */
public class SyncService {
    private static final String BRANCH = "NDAGANI";   // decision B

    private final ProductDao productDao = new ProductDaoImpl();
    private final SaleDao    saleDao    = new SaleDaoImpl();

    /**
     * Connects to the head office RMI service, updates local product prices,
     * and submits today's total sales for the Ndagani branch.
     *
     * @return a summary message showing how many prices were updated and the total submitted
     * @throws Exception if the RMI connection fails or a database error happens
     */
    public String syncToday() throws Exception {
        HeadOfficeService svc = (HeadOfficeService) LocateRegistry.getRegistry("localhost", 1099)
                .lookup("HeadOfficeService");

        List<PriceUpdate> updates = svc.getPriceUpdates();
        for (PriceUpdate u : updates) {
            productDao.updatePriceByName(u.getProductName(), u.getNewUnitPrice());
        }
        double total = saleDao.dailyTotal(LocalDate.now());
        svc.submitDailyTotal(BRANCH, LocalDate.now(), total);
        return "Applied " + updates.size() + " price updates. Submitted total: KES " + total;
    }
}
