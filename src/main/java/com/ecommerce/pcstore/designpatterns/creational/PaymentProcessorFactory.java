package com.ecommerce.pcstore.designpatterns.creational;

import com.ecommerce.pcstore.designpatterns.structural.ExternalPaymentGateway;
import com.ecommerce.pcstore.designpatterns.structural.PaymentAdapter;
import com.ecommerce.pcstore.model.PaymentMethod;
import org.springframework.stereotype.Component;

/** FACTORY METHOD (Creational pattern)*/
@Component
public class PaymentProcessorFactory {

    public PaymentProcessor getProcessor(PaymentMethod method) {
        return switch (method) {
            // CARD се обработва през Adapter - виж designpatterns.structural.PaymentAdapter
            case CARD -> new PaymentAdapter(new ExternalPaymentGateway());
            case CASH_ON_DELIVERY -> new CashOnDeliveryPaymentProcessor();
        };
    }
}
