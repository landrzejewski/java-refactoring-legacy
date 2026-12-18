package pl.training.workshop.m1.s07_rewrite_vs_refactor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * „Przepisany” kalkulator faktur: krótki, czytelny, napisany od zera na podstawie dokumentacji
 * („VAT 23% albo 5% od sumy netto w każdej stawce”). Wygląda lepiej niż stary - i gubi trzy reguły, których
 * dokumentacja nie opisywała. Pokazuje to {@code RewriteGapTest}. Nie poprawiaj go: to materiał sceny.
 */
public class NewInvoiceCalculator implements InvoiceCalculation {

    @Override
    public InvoiceTotals calculate(List<InvoiceLine> lines, String buyerVatId) {
        Map<VatCategory, BigDecimal> netByCategory = lines.stream().collect(Collectors.groupingBy(
                InvoiceLine::category, Collectors.reducing(BigDecimal.ZERO, InvoiceLine::net, BigDecimal::add)));
        BigDecimal net = netByCategory.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2);
        BigDecimal vat = netByCategory.entrySet().stream()
                .map(entry -> entry.getValue().multiply(entry.getKey().rate()).setScale(2, RoundingMode.HALF_UP))
                .reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
        return new InvoiceTotals(net, vat, net.add(vat));
    }
}
