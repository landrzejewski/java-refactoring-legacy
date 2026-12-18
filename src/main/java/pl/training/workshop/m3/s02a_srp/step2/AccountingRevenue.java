package pl.training.workshop.m3.s02a_srp.step2;

import static java.math.BigDecimal.ZERO;

import java.math.BigDecimal;
import java.util.List;

import pl.training.workshop.m3.s02a_srp.Order;
import pl.training.workshop.m3.s02a_srp.RevenueReport;

/**
 * Przychód dla księgowości. Ma WŁASNĄ formułę wartości zamówienia. Dziś jest identyczna z formułą rankingu,
 * ale to nie jest powtórzenie wiedzy (DRY, punkt 3.1): o tej decyduje księgowość, o tamtej sprzedaż.
 */
public final class AccountingRevenue implements RevenueReport {

    @Override
    public BigDecimal revenue(List<Order> orders) {
        return orders.stream().map(this::netValue).reduce(ZERO, BigDecimal::add);
    }

    /** Wartość zamówienia według księgowości: bez kosztu dostawy. */
    private BigDecimal netValue(Order order) {
        return order.total().subtract(order.shippingCost());
    }
}
