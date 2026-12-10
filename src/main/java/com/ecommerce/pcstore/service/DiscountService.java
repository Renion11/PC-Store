package com.ecommerce.pcstore.service;

import com.ecommerce.pcstore.designpatterns.behavioral.*;
import com.ecommerce.pcstore.model.Discount;
import com.ecommerce.pcstore.repository.DiscountRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class DiscountService {

    private final DiscountRepository discountRepository;

    public DiscountService(DiscountRepository discountRepository) {
        this.discountRepository = discountRepository;
    }

    public Optional<Discount> findActiveByCode(String code) {
        if (code == null || code.isBlank()) {
            return Optional.empty();
        }
        return discountRepository.findByCodeAndActiveTrue(code);
    }

    public DiscountStrategy toStrategy(Discount discount) {
        if (discount == null) {
            return new NoDiscountStrategy();
        }
        return switch (discount.getType()) {
            case PERCENTAGE -> new PercentageDiscountStrategy(discount.getValue());
            case FIXED -> new FixedDiscountStrategy(discount.getValue());
        };
    }
}
