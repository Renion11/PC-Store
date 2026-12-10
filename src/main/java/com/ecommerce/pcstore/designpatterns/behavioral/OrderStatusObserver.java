package com.ecommerce.pcstore.designpatterns.behavioral;

import com.ecommerce.pcstore.model.Order;

public interface OrderStatusObserver {
    void onStatusChanged(Order order);
}
