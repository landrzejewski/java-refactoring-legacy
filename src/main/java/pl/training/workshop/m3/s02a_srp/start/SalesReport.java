package pl.training.workshop.m3.s02a_srp.start;

import static java.math.BigDecimal.ZERO;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import pl.training.workshop.m3.s02a_srp.BestsellerReport;
import pl.training.workshop.m3.s02a_srp.Order;
import pl.training.workshop.m3.s02a_srp.RevenueReport;

/**
 * Jedna klasa, dwóch aktorów (slajd 3.2 „SRP: wspólny kod dwóch aktorów”). Obie metody korzystają ze
 * wspólnego {@code netValue}. Zmiana zlecona przez sprzedaż w {@code netValue} po cichu zmieni przychód
 * księgowości.
 */
public class SalesReport implements RevenueReport, BestsellerReport {

    @Override
    public BigDecimal revenue(List<Order> orders) {                       // aktor: księgowość
        return orders.stream().map(this::netValue).reduce(ZERO, BigDecimal::add);
    }

    @Override
    public Map<String, BigDecimal> bestsellers(List<Order> orders) {      // aktor: dział sprzedaży
        Map<String, BigDecimal> byProduct = new HashMap<>();
        for (Order order : orders) {
            byProduct.merge(order.product(), netValue(order), BigDecimal::add);
        }
        Map<String, BigDecimal> ranking = new LinkedHashMap<>();
        byProduct.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .forEach(entry -> ranking.put(entry.getKey(), entry.getValue()));
        return ranking;
    }

    private BigDecimal netValue(Order order) {                            // wspólna metoda pomocnicza
        return order.total().subtract(order.shippingCost());
    }
}
