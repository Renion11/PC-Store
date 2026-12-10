package com.ecommerce.pcstore.designpatterns.behavioral;

import java.math.BigDecimal;

/** "Нулева" стратегия - връща сумата непроменена, когато няма приложена отстъпка. */
public class NoDiscountStrategy implements DiscountStrategy {
    @Override
    public BigDecimal apply(BigDecimal originalAmount) {
        return originalAmount;
    }

    @Override
    public String getDescription() {
        return "без отстъпка";
    }
}
