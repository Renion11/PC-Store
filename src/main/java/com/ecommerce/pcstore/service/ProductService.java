package com.ecommerce.pcstore.service;

import com.ecommerce.pcstore.model.ComponentType;
import com.ecommerce.pcstore.model.Product;
import com.ecommerce.pcstore.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> findAllActive() {
        return productRepository.findByActiveTrue();
    }

    public List<Product> findByCategory(Long categoryId) {
        return productRepository.findByCategoryIdAndActiveTrue(categoryId);
    }

    public List<Product> search(String term) {
        if (term == null || term.isBlank()) {
            return findAllActive();
        }
        return productRepository.search(term);
    }

    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Няма продукт с id " + id));
    }

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    public Product save(Product product) {
        return productRepository.save(product);
    }

    public void deactivate(Long id) {
        Product product = findById(id);
        product.setActive(false);
        productRepository.save(product);
    }

    public List<Product> findCompatibleMotherboards(String socket) {
        return productRepository.findByComponentTypeAndSocketAndActiveTrue(ComponentType.MOTHERBOARD, socket);
    }
}
