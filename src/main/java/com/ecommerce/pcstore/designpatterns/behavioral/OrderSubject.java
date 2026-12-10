package com.ecommerce.pcstore.designpatterns.behavioral;

import com.ecommerce.pcstore.model.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/** OBSERVER (Behavioral pattern)*/
@Component
public class OrderSubject {

    private final List<OrderStatusObserver> observers = new ArrayList<>();

    public OrderSubject() {
        // Регистрираме стандартния известителен канал по подразбиране.
        observers.add(new EmailNotificationObserver());
    }

    public void subscribe(OrderStatusObserver observer) {
        observers.add(observer);
    }

    public void unsubscribe(OrderStatusObserver observer) {
        observers.remove(observer);
    }

    public void notifyStatusChanged(Order order) {
        for (OrderStatusObserver observer : observers) {
            observer.onStatusChanged(order);
        }
    }
}
