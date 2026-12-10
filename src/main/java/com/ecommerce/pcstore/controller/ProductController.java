package com.ecommerce.pcstore.controller;

import com.ecommerce.pcstore.model.Product;
import com.ecommerce.pcstore.service.CompatibilityService;
import com.ecommerce.pcstore.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class ProductController {

    private final ProductService productService;
    private final CompatibilityService compatibilityService;

    public ProductController(ProductService productService, CompatibilityService compatibilityService) {
        this.productService = productService;
        this.compatibilityService = compatibilityService;
    }

    @GetMapping("/products/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Product product = productService.findById(id);
        model.addAttribute("product", product);
        model.addAttribute("compatibleMotherboards", compatibilityService.suggestMotherboardsFor(product));
        return "product-detail";
    }
}
