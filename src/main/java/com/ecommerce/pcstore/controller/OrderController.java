package com.ecommerce.pcstore.controller;

import com.ecommerce.pcstore.model.Customer;
import com.ecommerce.pcstore.model.Order;
import com.ecommerce.pcstore.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final CurrentUser currentUser;

    public OrderController(OrderService orderService, CurrentUser currentUser) {
        this.orderService = orderService;
        this.currentUser = currentUser;
    }

    @GetMapping
    public String history(HttpSession session, Model model) {
        Customer customer = currentUser.require(session);
        model.addAttribute("orders", orderService.findByCustomer(customer.getId()));
        return "orders";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, HttpSession session, Model model) {
        Customer customer = currentUser.require(session);
        Order order = orderService.findById(id);
        if (!order.getCustomer().getId().equals(customer.getId()) && !currentUser.isAdmin(session)) {
            throw new IllegalStateException("Нямате достъп до тази поръчка");
        }
        model.addAttribute("order", order);
        return "order-detail";
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id, HttpSession session) {
        Customer customer = currentUser.require(session);
        Order order = orderService.findById(id);
        if (!order.getCustomer().getId().equals(customer.getId())) {
            throw new IllegalStateException("Нямате достъп до тази поръчка");
        }
        orderService.cancel(id);
        return "redirect:/orders/" + id;
    }
}
