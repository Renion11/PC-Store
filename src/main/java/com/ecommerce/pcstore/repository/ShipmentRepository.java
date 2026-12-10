package com.ecommerce.pcstore.repository;

import com.ecommerce.pcstore.model.Shipment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShipmentRepository extends JpaRepository<Shipment, Long> {
}
