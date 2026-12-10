package com.ecommerce.pcstore.service;

import com.ecommerce.pcstore.model.Inventory;
import com.ecommerce.pcstore.model.Product;
import com.ecommerce.pcstore.repository.InventoryRepository;
import org.springframework.stereotype.Service;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    public InventoryService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    public boolean isAvailable(Product product, int requestedQuantity) {
        Inventory inventory = product.getInventory();
        return inventory != null && inventory.hasEnough(requestedQuantity);
    }

    public void reserve(Product product, int quantity) {
        Inventory inventory = product.getInventory();
        if (inventory == null || !inventory.hasEnough(quantity)) {
            throw new IllegalStateException("Недостатъчна наличност за продукт: " + product.getName());
        }
        inventory.setQuantity(inventory.getQuantity() - quantity);
        inventoryRepository.save(inventory);
    }

    public void restock(Product product, int quantity) {
        Inventory inventory = product.getInventory();
        if (inventory != null) {
            inventory.setQuantity(inventory.getQuantity() + quantity);
            inventoryRepository.save(inventory);
        }
    }
}
