package com.ecommerce.pcstore.controller;

import com.ecommerce.pcstore.model.Address;
import com.ecommerce.pcstore.model.Customer;
import com.ecommerce.pcstore.repository.AddressRepository;
import com.ecommerce.pcstore.service.CustomerService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final CustomerService customerService;
    private final AddressRepository addressRepository;
    private final CurrentUser currentUser;

    public ProfileController(CustomerService customerService, AddressRepository addressRepository,
                              CurrentUser currentUser) {
        this.customerService = customerService;
        this.addressRepository = addressRepository;
        this.currentUser = currentUser;
    }

    @GetMapping
    public String view(HttpSession session, Model model) {
        Customer customer = currentUser.require(session);
        model.addAttribute("customer", customer);
        model.addAttribute("addresses", addressRepository.findByCustomerId(customer.getId()));
        return "profile";
    }

    @PostMapping("/update")
    public String update(@RequestParam String name, HttpSession session) {
        Customer customer = currentUser.require(session);
        customer.setName(name);
        customerService.update(customer);
        return "redirect:/profile";
    }

    @PostMapping("/addresses/add")
    public String addAddress(@RequestParam String city,
                              @RequestParam String street,
                              @RequestParam String postCode,
                              HttpSession session) {
        Customer customer = currentUser.require(session);
        addressRepository.save(new Address(city, street, postCode, customer));
        return "redirect:/profile";
    }

    @PostMapping("/addresses/{id}/delete")
    public String deleteAddress(@PathVariable Long id, HttpSession session) {
        currentUser.require(session);
        addressRepository.deleteById(id);
        return "redirect:/profile";
    }
}
