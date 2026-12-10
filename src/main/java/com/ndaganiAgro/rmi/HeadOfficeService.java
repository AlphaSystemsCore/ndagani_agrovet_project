package com.ndaganiAgro.rmi;

import com.ndaganiAgro.model.PriceUpdate;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.time.LocalDate;
import java.util.List;

// TASK 6(a): exactly the two methods the brief requires
public interface HeadOfficeService extends Remote {
    List<PriceUpdate> getPriceUpdates() throws RemoteException;
    void submitDailyTotal(String branchCode, LocalDate date, double total) throws RemoteException;
}