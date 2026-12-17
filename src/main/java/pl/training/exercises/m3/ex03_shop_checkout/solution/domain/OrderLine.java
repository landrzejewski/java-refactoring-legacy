package pl.training.exercises.m3.ex03_shop_checkout.solution.domain;

import java.math.BigDecimal;

public record OrderLine(Product product, int quantity) {

    public BigDecimal value() {
        return product.price().multiply(BigDecimal.valueOf(quantity));
    }
}
