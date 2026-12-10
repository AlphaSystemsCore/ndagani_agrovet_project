package com.ndaganiAgro.rmi;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

// TASK 6(a): server registers implementation on port 1099
public class RmiServer {
    public static void main(String[] args) throws Exception {
        Registry reg = LocateRegistry.createRegistry(1099);
        reg.rebind("HeadOfficeService", new HeadOfficeServiceImpl());
        System.out.println("RMI Head Office service running on port 1099");
    }
}