package com.ecommerce.pcstore.designpatterns.behavioral;

import com.ecommerce.pcstore.model.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EmailNotificationObserver implements OrderStatusObserver {

    private static final Logger log = LoggerFactory.getLogger(EmailNotificationObserver.class);

    @Override
    public void onStatusChanged(Order order) {
        log.info("[EMAIL до {}] Поръчка #{} вече е в статус: {}",
                order.getCustomer().getEmail(), order.getId(), order.getStatus());
    }
}
