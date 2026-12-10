package com.ecommerce.pcstore.designpatterns.creational;

import com.ecommerce.pcstore.model.Order;
import com.ecommerce.pcstore.model.Payment;
import com.ecommerce.pcstore.model.PaymentMethod;
import com.ecommerce.pcstore.model.PaymentStatus;

public class CashOnDeliveryPaymentProcessor implements PaymentProcessor {
    @Override
    public Payment process(Order order) {
        Payment payment = new Payment(PaymentMethod.CASH_ON_DELIVERY, PaymentStatus.PENDING, order);
        order.setPayment(payment);
        return payment;
    }
}
