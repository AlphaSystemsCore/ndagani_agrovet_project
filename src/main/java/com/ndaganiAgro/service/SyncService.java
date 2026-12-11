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
 * Service responsible for synchronizing local branch data with the head office via Java RMI.
 * <p>
 * Connects to the {@link HeadOfficeService} registry to pull updated product pricing
 * into the local database and submit the daily sales revenue total for the
 * {@code NDAGANI} branch.
 * </p>
 */

public class SyncService {
    private static final String BRANCH = "NDAGANI";   // decision B

    private final ProductDao productDao = new ProductDaoImpl();
    private final SaleDao    saleDao    = new SaleDaoImpl();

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