package com.ecommerce.pcstore.designpatterns.behavioral;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class FixedDiscountStrategy implements DiscountStrategy {

    private final BigDecimal fixedAmount;

    public FixedDiscountStrategy(BigDecimal fixedAmount) {
        this.fixedAmount = fixedAmount;
    }

    @Override
    public BigDecimal apply(BigDecimal originalAmount) {
        return originalAmount.subtract(fixedAmount).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getDescription() {
        return fixedAmount + " лв. фиксирана отстъпка";
    }
}
