package pl.training.workshop.m3.s02a_srp.step1;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import pl.training.workshop.m3.s02a_srp.BestsellerReport;
import pl.training.workshop.m3.s02a_srp.Order;

/** Krok 1: przychód wyjechał do {@link AccountingRevenue}. Zostało to, co zleca dział sprzedaży. */
public class SalesReport implements BestsellerReport {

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

    private BigDecimal netValue(Order order) {
        return order.total().subtract(order.shippingCost());
    }
}
