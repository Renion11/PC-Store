package com.ecommerce.pcstore.designpatterns.behavioral;

import java.math.BigDecimal;

/** STRATEGY (Behavioral pattern) - общ интерфейс.*/
public interface DiscountStrategy {
    BigDecimal apply(BigDecimal originalAmount);
    String getDescription();
}
