package com.ndaganiAgro.service;

import com.ndaganiAgro.dao.ProductDao;
import com.ndaganiAgro.dao.ProductDaoImpl;
import com.ndaganiAgro.dao.SaleDao;
import com.ndaganiAgro.dao.SaleDaoImpl;
import com.ndaganiAgro.model.PriceUpdate;
import com.ndaganiAgro.rmi.HeadOfficeService;

import java.rmi.registry.LocateRegistry;
import java.time.LocalDate;
import java.util.List;

// TASK 6(b): calls RMI, applies updates, submits total; used inside a javafx Task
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