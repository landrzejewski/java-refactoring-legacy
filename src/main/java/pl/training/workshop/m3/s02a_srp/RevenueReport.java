package pl.training.workshop.m3.s02a_srp;

import java.math.BigDecimal;
import java.util.List;

/** Przychód dla księgowości: wartość zamówień BEZ kosztu dostawy. Kontrakt - nie zmieniaj. */
public interface RevenueReport {
    BigDecimal revenue(List<Order> orders);
}
