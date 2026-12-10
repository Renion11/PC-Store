package com.ecommerce.pcstore.controller;

import com.ecommerce.pcstore.model.Customer;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelController {

    private final CurrentUser currentUser;

    public GlobalModelController(CurrentUser currentUser) {
        this.currentUser = currentUser;
    }

    @ModelAttribute("loggedInCustomer")
    public Customer loggedInCustomer(HttpSession session) {
        return currentUser.getOrNull(session);
    }

    @ModelAttribute("isAdmin")
    public boolean isAdmin(HttpSession session) {
        return currentUser.isAdmin(session);
    }
}
