package com.ecommerce.pcstore.controller;

import com.ecommerce.pcstore.model.Cart;
import com.ecommerce.pcstore.model.Customer;
import com.ecommerce.pcstore.model.Product;
import com.ecommerce.pcstore.service.CartService;
import com.ecommerce.pcstore.service.ProductService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;
    private final ProductService productService;
    private final CurrentUser currentUser;

    public CartController(CartService cartService, ProductService productService, CurrentUser currentUser) {
        this.cartService = cartService;
        this.productService = productService;
        this.currentUser = currentUser;
    }

    @GetMapping
    public String view(HttpSession session, Model model) {
        Customer customer = currentUser.require(session);
        Cart cart = cartService.getOrCreateCart(customer);
        model.addAttribute("cart", cart);
        model.addAttribute("subtotal", cartService.calculateSubtotal(cart));
        return "cart";
    }

    @PostMapping("/add")
    public String add(@RequestParam Long productId,
                       @RequestParam(defaultValue = "1") int quantity,
                       HttpSession session) {
        Customer customer = currentUser.require(session);
        Product product = productService.findById(productId);
        cartService.addItem(customer, product, quantity);
        return "redirect:/cart";
    }

    @PostMapping("/update")
    public String update(@RequestParam Long cartItemId,
                          @RequestParam int quantity,
                          HttpSession session) {
        Customer customer = currentUser.require(session);
        cartService.updateQuantity(customer, cartItemId, quantity);
        return "redirect:/cart";
    }

    @PostMapping("/remove")
    public String remove(@RequestParam Long cartItemId, HttpSession session) {
        Customer customer = currentUser.require(session);
        cartService.removeItem(customer, cartItemId);
        return "redirect:/cart";
    }
}
