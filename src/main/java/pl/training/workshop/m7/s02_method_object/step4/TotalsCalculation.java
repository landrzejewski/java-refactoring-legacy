package pl.training.workshop.m7.s02_method_object.step4;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.workshop.m7.s02_method_object.Line;
import pl.training.workshop.m7.s02_method_object.Order;
import pl.training.workshop.m7.s02_method_object.Totals;

/**
 * Obiekt metody (Extract Method Object), krok 4 z 4: etapy wyodrębnione jako metody bez parametrów
 * i bez wartości zwracanej - dzielą stan przez pola.
 *
 * <p>Kolejność wywołań w {@link #compute()} jest teraz kolejnością obliczeń. Etapy od siebie zależą:
 * kupon liczy się od kwoty, do której {@link #addHandlingFee()} doliczyło już opłatę za małe zamówienie.
 * Zamiana tych dwóch wywołań zmienia wynik.
 */
class TotalsCalculation {
    private final Order order;                      // parametr metody
    private BigDecimal net = BigDecimal.ZERO;       // dawne zmienne lokalne
    private BigDecimal handlingFee = BigDecimal.ZERO;
    private BigDecimal discount = BigDecimal.ZERO;
    private BigDecimal tax = BigDecimal.ZERO;
    private BigDecimal gross = BigDecimal.ZERO;
    private int discountedLines;

    TotalsCalculation(Order order) {
        this.order = order;
    }

    Totals compute() {
        sumLines();
        addHandlingFee();
        applyPercentDiscount();   // po addHandlingFee: baza kuponu zawiera opłatę
        addTax();
        return new Totals(net, handlingFee, discount, tax, gross, discountedLines);
    }

    // linie: wartość, promocja wielosztukowa (10% od 5 sztuk), opłata za pakowanie towaru delikatnego
    private void sumLines() {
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
    }

    // opłata manipulacyjna za małe zamówienie (poniżej 50 zł)
    private void addHandlingFee() {
        if (net.signum() > 0 && net.compareTo(new BigDecimal("50.00")) < 0) {
            handlingFee = handlingFee.add(new BigDecimal("9.99"));
        }
    }

    // kupon: nie łączy się z promocją wielosztukową; liczony od wartości towaru RAZEM z opłatami
    private void applyPercentDiscount() {
        if (order.couponPercent() > 0 && discountedLines == 0) {
            BigDecimal base = net.add(handlingFee);
            discount = base.multiply(BigDecimal.valueOf(order.couponPercent()))
                    .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        }
    }

    // VAT 23% od kwoty po rabacie, zaokrąglony raz dla całego zamówienia
    private void addTax() {
        BigDecimal taxable = net.add(handlingFee).subtract(discount);
        tax = taxable.multiply(new BigDecimal("0.23")).setScale(2, RoundingMode.HALF_UP);
        gross = taxable.add(tax);
    }
}
