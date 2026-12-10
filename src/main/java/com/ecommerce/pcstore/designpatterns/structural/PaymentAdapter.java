package com.ecommerce.pcstore.designpatterns.structural;

import com.ecommerce.pcstore.designpatterns.creational.PaymentProcessor;
import com.ecommerce.pcstore.model.Order;
import com.ecommerce.pcstore.model.Payment;
import com.ecommerce.pcstore.model.PaymentMethod;
import com.ecommerce.pcstore.model.PaymentStatus;

/** ADAPTER (Structural pattern)*/
public class PaymentAdapter implements PaymentProcessor {

    private final ExternalPaymentGateway gateway;

    public PaymentAdapter(ExternalPaymentGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public Payment process(Order order) {
        boolean success = gateway.makeTransaction(order.getTotalAmount().doubleValue());
        Payment payment = new Payment(PaymentMethod.CARD,
                success ? PaymentStatus.COMPLETED : PaymentStatus.FAILED, order);
        order.setPayment(payment);
        return payment;
    }
}
