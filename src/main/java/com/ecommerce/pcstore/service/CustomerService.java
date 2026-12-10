package com.ecommerce.pcstore.service;

import com.ecommerce.pcstore.model.Customer;
import com.ecommerce.pcstore.model.Role;
import com.ecommerce.pcstore.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;


@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public Customer register(String name, String email, String password) {
        if (customerRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Вече съществува потребител с този имейл");
        }
        Customer customer = new Customer(name, email, password, Role.CUSTOMER);
        return customerRepository.save(customer);
    }

    public Optional<Customer> authenticate(String email, String password) {
        return customerRepository.findByEmail(email)
                .filter(c -> c.getPassword().equals(password));
    }

    public Customer findById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Няма клиент с id " + id));
    }

    public Customer update(Customer customer) {
        return customerRepository.save(customer);
    }
}
