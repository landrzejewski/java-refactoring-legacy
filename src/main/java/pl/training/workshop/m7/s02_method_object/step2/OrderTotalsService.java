package pl.training.workshop.m7.s02_method_object.step2;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.workshop.m7.s02_method_object.Line;
import pl.training.workshop.m7.s02_method_object.Order;
import pl.training.workshop.m7.s02_method_object.Totals;
import pl.training.workshop.m7.s02_method_object.TotalsCalculator;

/**
 * Krok 2: usługa jeszcze liczy sama. {@link TotalsCalculation#compute()} ma już kopię ciała, ale nikt jej nie woła.
 */
public class OrderTotalsService implements TotalsCalculator {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderTotalsService() {
    }

    @Override
    public Totals totals(Order order) {
        BigDecimal net = BigDecimal.ZERO;
        BigDecimal handlingFee = BigDecimal.ZERO;
        BigDecimal discount = BigDecimal.ZERO;
        BigDecimal tax = BigDecimal.ZERO;
        BigDecimal gross = BigDecimal.ZERO;
        int discountedLines = 0;

        // linie: wartość, promocja wielosztukowa (10% od 5 sztuk), opłata za pakowanie towaru delikatnego
        for (Line line : order.lines()) {
            BigDecimal value = line.unitPrice().multiply(BigDecimal.valueOf(line.quantity()));
            if (line.quantity() >= 5) {
                BigDecimal lineDiscount = value.multiply(new BigDecimal("0.10")).setScale(2, RoundingMode.HALF_UP);
                value = value.subtract(lineDiscount);
                discountedLines++;
            }
            net = net.add(value);
            if (line.fragile()) {
                handlingFee = handlingFee.add(new BigDecimal("4.50"));
            }
        }

        // opłata manipulacyjna za małe zamówienie (poniżej 50 zł)
        if (net.signum() > 0 && net.compareTo(new BigDecimal("50.00")) < 0) {
            handlingFee = handlingFee.add(new BigDecimal("9.99"));
        }

        // kupon: nie łączy się z promocją wielosztukową; liczony od wartości towaru RAZEM z opłatami
        if (order.couponPercent() > 0 && discountedLines == 0) {
            BigDecimal base = net.add(handlingFee);
            discount = base.multiply(BigDecimal.valueOf(order.couponPercent()))
                    .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        }

        // VAT 23% od kwoty po rabacie, zaokrąglony raz dla całego zamówienia
        BigDecimal taxable = net.add(handlingFee).subtract(discount);
        tax = taxable.multiply(new BigDecimal("0.23")).setScale(2, RoundingMode.HALF_UP);
        gross = taxable.add(tax);

        return new Totals(net, handlingFee, discount, tax, gross, discountedLines);
    }
}
