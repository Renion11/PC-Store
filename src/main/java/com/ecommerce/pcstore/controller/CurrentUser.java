package com.ecommerce.pcstore.controller;

import com.ecommerce.pcstore.model.Customer;
import com.ecommerce.pcstore.service.CustomerService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;

@Component
public class CurrentUser {

    private final CustomerService customerService;

    public CurrentUser(CustomerService customerService) {
        this.customerService = customerService;
    }

    public Customer require(HttpSession session) {
        Long id = (Long) session.getAttribute("customerId");
        if (id == null) {
            throw new IllegalStateException("Необходим е вход в системата");
        }
        return customerService.findById(id);
    }

    public Customer getOrNull(HttpSession session) {
        Long id = (Long) session.getAttribute("customerId");
        return id == null ? null : customerService.findById(id);
    }

    public boolean isAdmin(HttpSession session) {
        Object role = session.getAttribute("role");
        return "ADMIN".equals(role);
    }
}
