package com.ecommerce.pcstore.designpatterns.creational;

import com.ecommerce.pcstore.model.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** BUILDER (Creational pattern)*/
public class OrderBuilder {

    private final Order order;

    private OrderBuilder() {
        this.order = new Order();
        this.order.setOrderDate(LocalDateTime.now());
        this.order.setStatus(OrderStatus.CREATED);
    }

    public static OrderBuilder newOrder() {
        return new OrderBuilder();
    }

    public OrderBuilder forCustomer(Customer customer) {
        order.setCustomer(customer);
        return this;
    }

    public OrderBuilder shippingTo(Address address) {
        order.setShippingAddress(address);
        return this;
    }

    public OrderBuilder withDiscount(Discount discount) {
        order.setDiscount(discount);
        return this;
    }

    public OrderBuilder addItem(Product product, int quantity) {
        OrderItem item = new OrderItem(quantity, product.getPrice(), order, product);
        order.getItems().add(item);
        return this;
    }

    public OrderBuilder withTotal(BigDecimal total) {
        order.setTotalAmount(total);
        return this;
    }

    public Order build() {
        if (order.getCustomer() == null) {
            throw new IllegalStateException("Поръчката трябва да има клиент");
        }
        if (order.getItems().isEmpty()) {
            throw new IllegalStateException("Поръчката трябва да съдържа поне един артикул");
        }
        return order;
    }
}
