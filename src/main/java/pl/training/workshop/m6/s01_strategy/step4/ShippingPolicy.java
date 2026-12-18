package pl.training.workshop.m6.s01_strategy.step4;

import java.math.BigDecimal;

import pl.training.workshop.m6.s01_strategy.Order;

/** Strategia: wspólny interfejs algorytmu kosztu dostawy (slajd 6.1, „Wzorzec Strategia”). */
interface ShippingPolicy {
    BigDecimal cost(Order order);
}
