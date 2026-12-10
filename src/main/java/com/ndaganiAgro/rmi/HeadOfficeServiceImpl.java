package com.ndaganiAgro.rmi;

import com.ndaganiAgro.model.PriceUpdate;

import java.math.BigDecimal;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDate;
import java.util.List;

public class HeadOfficeServiceImpl extends UnicastRemoteObject implements HeadOfficeService {

    public HeadOfficeServiceImpl() throws RemoteException { super(); }

    @Override
    public List<PriceUpdate> getPriceUpdates() {
        // Demo data — a real head office would read these from its own DB.
        return List.of(
                new PriceUpdate("DAP Fertiliser 50kg",  new BigDecimal("3350.00")),
                new PriceUpdate("Hybrid Maize Seed 2kg", new BigDecimal("680.00"))
        );
    }

    @Override
    public void submitDailyTotal(String branchCode, LocalDate date, double total) {
        System.out.println("[HeadOffice] " + branchCode + " " + date + " total=" + total);
    }
}