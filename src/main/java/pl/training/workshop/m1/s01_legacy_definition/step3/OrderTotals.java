package pl.training.workshop.m1.s01_legacy_definition.step3;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import pl.training.workshop.m1.s01_legacy_definition.CartLine;
import pl.training.workshop.m1.s01_legacy_definition.Totals;
import pl.training.workshop.m1.s01_legacy_definition.TotalsCalculation;

/**
 * Krok 2: defekt VAT od dostawy jest nazwany i utrwalony testem, a nie naprawiony.
 *
 * <p>Krok 1: kod bez zmian, ale jego zachowanie opisują testy charakteryzujące ({@code OrderTotalsContractTest},
 * grupa „krok 1”). W sensie Feathersa to już nie jest kod legacy: po każdej zmianie w kilka sekund wiadomo,
 * czy sumy są takie jak wcześniej.
 *
 * <p>Regulamin sklepu, §4: „VAT 23% naliczamy od wartości towarów po rabatach oraz od kosztu dostawy”.
 */
public class OrderTotals implements TotalsCalculation {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderTotals() {
    }

    @Override
    public Totals calculate(List<CartLine> lines, int paidOrders) {
        BigDecimal goods = BigDecimal.ZERO;
        for (CartLine l : lines) {
            goods = goods.add(l.netPrice().multiply(BigDecimal.valueOf(l.qty())));
        }
        // stały klient: 5% od 10 opłaconych zamówień
        BigDecimal discount = new BigDecimal("0.00");
        if (paidOrders >= 10) {
            discount = goods.multiply(new BigDecimal("0.05")).setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal afterDiscount = goods.subtract(discount);
        BigDecimal shipping = afterDiscount.compareTo(new BigDecimal("200")) < 0
                ? new BigDecimal("14.99") : new BigDecimal("0.00");
        // DEFEKT utrwalony testem defect_shippingNotTaxed: regulamin §4 każe liczyć VAT także od dostawy.
        // Naprawa zmienia kwoty na fakturach, więc to osobna decyzja właściciela reguły, osobny test i commit.
        BigDecimal vat = afterDiscount.multiply(new BigDecimal("0.23")).setScale(2, RoundingMode.HALF_UP);
        BigDecimal gross = afterDiscount.add(shipping).add(vat);
        return new Totals(goods, discount, shipping, vat, gross);
    }
}
