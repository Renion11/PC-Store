package com.ecommerce.pcstore.repository;

import com.ecommerce.pcstore.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}
