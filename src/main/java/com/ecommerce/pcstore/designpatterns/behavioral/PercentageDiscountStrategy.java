package com.ecommerce.pcstore.designpatterns.behavioral;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** STRATEGY (Behavioral pattern)*/
public class PercentageDiscountStrategy implements DiscountStrategy {

    private final BigDecimal percentage;

    public PercentageDiscountStrategy(BigDecimal percentage) {
        this.percentage = percentage;
    }

    @Override
    public BigDecimal apply(BigDecimal originalAmount) {
        BigDecimal factor = BigDecimal.ONE.subtract(
                percentage.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP));
        return originalAmount.multiply(factor).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getDescription() {
        return percentage + "% отстъпка";
    }
}
