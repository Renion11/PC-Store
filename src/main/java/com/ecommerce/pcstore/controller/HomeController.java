package com.ecommerce.pcstore.controller;

import com.ecommerce.pcstore.model.Product;
import com.ecommerce.pcstore.repository.CategoryRepository;
import com.ecommerce.pcstore.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class HomeController {

    private final ProductService productService;
    private final CategoryRepository categoryRepository;

    public HomeController(ProductService productService, CategoryRepository categoryRepository) {
        this.productService = productService;
        this.categoryRepository = categoryRepository;
    }

    @GetMapping("/")
    public String catalog(@RequestParam(required = false) String q,
                           @RequestParam(required = false) Long categoryId,
                           Model model) {

        List<Product> products;
        if (q != null && !q.isBlank()) {
            products = productService.search(q);
        } else if (categoryId != null) {
            products = productService.findByCategory(categoryId);
        } else {
            products = productService.findAllActive();
        }

        model.addAttribute("products", products);
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("q", q);
        model.addAttribute("selectedCategoryId", categoryId);
        return "index";
    }
}
