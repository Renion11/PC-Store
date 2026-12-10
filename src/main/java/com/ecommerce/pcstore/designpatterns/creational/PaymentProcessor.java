package com.ecommerce.pcstore.designpatterns.creational;

import com.ecommerce.pcstore.model.Order;
import com.ecommerce.pcstore.model.Payment;

public interface PaymentProcessor {
    Payment process(Order order);
}
