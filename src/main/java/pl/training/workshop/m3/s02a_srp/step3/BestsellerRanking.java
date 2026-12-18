package pl.training.workshop.m3.s02a_srp.step3;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import pl.training.workshop.m3.s02a_srp.BestsellerReport;
import pl.training.workshop.m3.s02a_srp.Order;

/**
 * Ranking dla działu sprzedaży. Nazwa mówi, przed kim klasa odpowiada. Własna formuła wartości zamówienia -
 * zmiana zlecona przez sprzedaż nie może dotknąć przychodu księgowości.
 */
public final class BestsellerRanking implements BestsellerReport {

    @Override
    public Map<String, BigDecimal> bestsellers(List<Order> orders) {
        Map<String, BigDecimal> byProduct = new HashMap<>();
        for (Order order : orders) {
            byProduct.merge(order.product(), rankingValue(order), BigDecimal::add);
        }
        Map<String, BigDecimal> ranking = new LinkedHashMap<>();
        byProduct.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .forEach(entry -> ranking.put(entry.getKey(), entry.getValue()));
        return ranking;
    }

    /**
     * Wartość zamówienia według działu sprzedaży: RAZEM z kosztem dostawy (zgłoszenie działu sprzedaży).
     * To już nie refaktoryzacja - nowa reguła, osobny commit i osobny test.
     */
    private BigDecimal rankingValue(Order order) {
        return order.total();
    }
}
