package com.ndaganiAgro.rmi;

import com.ndaganiAgro.model.PriceUpdate;

import java.math.BigDecimal;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDate;
import java.util.List;

/**
 * RMI server implementation of {@link HeadOfficeService} for handling branch sync requests.
 * Provides updated product prices and logs daily sales totals sent by branches.
 */
public class HeadOfficeServiceImpl extends UnicastRemoteObject implements HeadOfficeService {

    /**
     * Exports the remote head office service object over RMI.
     *
     * @throws RemoteException if exporting the remote object fails
     */
    public HeadOfficeServiceImpl() throws RemoteException { super(); }

    /**
     * Returns a list of updated product prices from the head office.
     *
     * @return a list of {@link PriceUpdate} objects
     */
    @Override
    public List<PriceUpdate> getPriceUpdates() {
        // Demo data — a real head office would read these from its own DB.
        return List.of(
                new PriceUpdate("DAP Fertiliser 50kg",  new BigDecimal("3350.00")),
                new PriceUpdate("Hybrid Maize Seed 2kg", new BigDecimal("680.00"))
        );
    }

    /**
     * Receives and prints the daily sales total submitted by a branch.
     *
     * @param branchCode the code identifying the branch
     * @param date       the date of the sales report
     * @param total      the total sales amount for the day
     */
    @Override
    public void submitDailyTotal(String branchCode, LocalDate date, double total) {
        System.out.println("[HeadOffice] " + branchCode + " " + date + " total=" + total);
    }
}
