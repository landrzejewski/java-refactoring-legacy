package pl.training.workshop.m3.s02a_srp;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Ranking produktów dla działu sprzedaży: produkt -&gt; wartość sprzedaży, od największej (przy remisie
 * alfabetycznie). Co jest „wartością sprzedaży”, decyduje dział sprzedaży. Kontrakt - nie zmieniaj.
 */
public interface BestsellerReport {
    Map<String, BigDecimal> bestsellers(List<Order> orders);
}
