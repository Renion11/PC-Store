package com.ecommerce.pcstore.service;

import com.ecommerce.pcstore.designpatterns.behavioral.OrderSubject;
import com.ecommerce.pcstore.model.Order;
import com.ecommerce.pcstore.model.OrderStatus;
import com.ecommerce.pcstore.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;


@Service
public class OrderService {


    private static final Set<OrderStatus> CANCELLABLE = Set.of(
            OrderStatus.CREATED, OrderStatus.PAID);

    private final OrderRepository orderRepository;
    private final OrderSubject orderSubject;

    public OrderService(OrderRepository orderRepository, OrderSubject orderSubject) {
        this.orderRepository = orderRepository;
        this.orderSubject = orderSubject;
    }

    public List<Order> findByCustomer(Long customerId) {
        return orderRepository.findByCustomerIdOrderByOrderDateDesc(customerId);
    }

    public List<Order> findAll() {
        return orderRepository.findAll();
    }

    public Order findById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Няма поръчка с id " + id));
    }

    public Order changeStatus(Long orderId, OrderStatus newStatus) {
        Order order = findById(orderId);
        order.setStatus(newStatus);
        Order saved = orderRepository.save(order);
        orderSubject.notifyStatusChanged(saved); // OBSERVER: уведомяваме регистрираните канали
        return saved;
    }

    public Order cancel(Long orderId) {
        Order order = findById(orderId);
        if (!CANCELLABLE.contains(order.getStatus())) {
            throw new IllegalStateException("Поръчка в статус " + order.getStatus() + " не може да бъде анулирана");
        }
        return changeStatus(orderId, OrderStatus.CANCELLED);
    }
}
