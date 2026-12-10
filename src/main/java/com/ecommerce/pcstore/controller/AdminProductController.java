package com.ecommerce.pcstore.controller;

import com.ecommerce.pcstore.model.*;
import com.ecommerce.pcstore.repository.CategoryRepository;
import com.ecommerce.pcstore.repository.InventoryRepository;
import com.ecommerce.pcstore.service.ProductService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@Controller
@RequestMapping("/admin/products")
public class AdminProductController {

    private final ProductService productService;
    private final CategoryRepository categoryRepository;
    private final InventoryRepository inventoryRepository;
    private final CurrentUser currentUser;

    public AdminProductController(ProductService productService, CategoryRepository categoryRepository,
                                   InventoryRepository inventoryRepository, CurrentUser currentUser) {
        this.productService = productService;
        this.categoryRepository = categoryRepository;
        this.inventoryRepository = inventoryRepository;
        this.currentUser = currentUser;
    }

    private void requireAdmin(HttpSession session) {
        currentUser.require(session);
        if (!currentUser.isAdmin(session)) {
            throw new IllegalStateException("Необходими са администраторски права");
        }
    }

    @GetMapping
    public String list(HttpSession session, Model model) {
        requireAdmin(session);
        model.addAttribute("products", productService.findAll());
        return "admin/products";
    }

    @GetMapping("/new")
    public String newForm(HttpSession session, Model model) {
        requireAdmin(session);
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("componentTypes", ComponentType.values());
        return "admin/product-form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, HttpSession session, Model model) {
        requireAdmin(session);
        model.addAttribute("product", productService.findById(id));
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("componentTypes", ComponentType.values());
        return "admin/product-form";
    }

    @PostMapping("/save")
    public String save(@RequestParam(required = false) Long id,
                        @RequestParam String name,
                        @RequestParam String description,
                        @RequestParam BigDecimal price,
                        @RequestParam Long categoryId,
                        @RequestParam ComponentType componentType,
                        @RequestParam(required = false) String brand,
                        @RequestParam(required = false) String socket,
                        @RequestParam(required = false) Integer warrantyMonths,
                        @RequestParam int quantity,
                        HttpSession session) {
        requireAdmin(session);
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Невалидна категория"));

        Product product = (id != null) ? productService.findById(id) : new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setCategory(category);
        product.setComponentType(componentType);
        product.setBrand(brand);
        product.setSocket(socket);
        product.setWarrantyMonths(warrantyMonths);
        product = productService.save(product);

        Inventory inventory = product.getInventory();
        if (inventory == null) {
            inventory = new Inventory(quantity, product);
        } else {
            inventory.setQuantity(quantity);
        }
        inventoryRepository.save(inventory);

        return "redirect:/admin/products";
    }

    @PostMapping("/{id}/deactivate")
    public String deactivate(@PathVariable Long id, HttpSession session) {
        requireAdmin(session);
        productService.deactivate(id);
        return "redirect:/admin/products";
    }
}
