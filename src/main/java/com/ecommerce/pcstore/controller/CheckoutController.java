package com.ecommerce.pcstore.controller;

import com.ecommerce.pcstore.designpatterns.structural.OrderFacade;
import com.ecommerce.pcstore.model.*;
import com.ecommerce.pcstore.repository.AddressRepository;
import com.ecommerce.pcstore.service.CartService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/checkout")
public class CheckoutController {

    private final CartService cartService;
    private final AddressRepository addressRepository;
    private final OrderFacade orderFacade;
    private final CurrentUser currentUser;

    public CheckoutController(CartService cartService, AddressRepository addressRepository,
                               OrderFacade orderFacade, CurrentUser currentUser) {
        this.cartService = cartService;
        this.addressRepository = addressRepository;
        this.orderFacade = orderFacade;
        this.currentUser = currentUser;
    }

    @GetMapping
    public String form(HttpSession session, Model model) {
        Customer customer = currentUser.require(session);
        Cart cart = cartService.getOrCreateCart(customer);
        model.addAttribute("cart", cart);
        model.addAttribute("subtotal", cartService.calculateSubtotal(cart));
        model.addAttribute("addresses", addressRepository.findByCustomerId(customer.getId()));
        model.addAttribute("paymentMethods", PaymentMethod.values());
        return "checkout";
    }

    @PostMapping("/place")
    public String placeOrder(@RequestParam Long addressId,
                              @RequestParam(required = false) String discountCode,
                              @RequestParam PaymentMethod paymentMethod,
                              HttpSession session) {
        Customer customer = currentUser.require(session);
        Cart cart = cartService.getOrCreateCart(customer);
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new IllegalArgumentException("Невалиден адрес за доставка"));

        Order order = orderFacade.checkout(customer, cart, address, discountCode, paymentMethod);
        return "redirect:/orders/" + order.getId();
    }
}
