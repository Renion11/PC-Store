package com.ecommerce.pcstore.designpatterns.structural;

public class ExternalPaymentGateway {

    public boolean makeTransaction(double value) {
        System.out.println("External transaction: " + value + " лв.");
        return true; // симулирано успешно плащане
    }
}
