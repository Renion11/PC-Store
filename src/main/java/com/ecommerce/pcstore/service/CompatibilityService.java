package com.ecommerce.pcstore.service;

import com.ecommerce.pcstore.model.ComponentType;
import com.ecommerce.pcstore.model.Product;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class CompatibilityService {

    private final ProductService productService;

    public CompatibilityService(ProductService productService) {
        this.productService = productService;
    }

    public boolean areCompatible(Product cpu, Product motherboard) {
        if (cpu.getComponentType() != ComponentType.CPU
                || motherboard.getComponentType() != ComponentType.MOTHERBOARD) {
            return false;
        }
        return cpu.getSocket() != null && cpu.getSocket().equalsIgnoreCase(motherboard.getSocket());
    }

    public List<Product> suggestMotherboardsFor(Product cpu) {
        if (cpu.getComponentType() != ComponentType.CPU || cpu.getSocket() == null) {
            return List.of();
        }
        return productService.findCompatibleMotherboards(cpu.getSocket());
    }
}
