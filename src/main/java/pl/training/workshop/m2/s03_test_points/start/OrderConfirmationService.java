package pl.training.workshop.m2.s03_test_points.start;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.workshop.m2.s03_test_points.Confirmation;
import pl.training.workshop.m2.s03_test_points.CustomerOrder;
import pl.training.workshop.m2.s03_test_points.Mailer;
import pl.training.workshop.m2.s03_test_points.OrderConfirmations;
import pl.training.workshop.m2.s03_test_points.OrderItem;
import pl.training.workshop.m2.s03_test_points.VatRates;

/**
 * Start: potwierdzenie zamówienia. Reguła ceny siedzi w prywatnym {@code calculateTotal}.
 *
 * <ul>
 *   <li>Miejsce zmiany (change point): {@code calculateTotal} - tam trafi przyszła zmiana cennika.</li>
 *   <li>Miejsce testowania (test point): {@link #confirm(CustomerOrder)} - zwrócone {@link Confirmation}
 *       i treść maila. Metody prywatnej nie da się wywołać inaczej niż przez metodę publiczną (slajd 2.3).</li>
 * </ul>
 */
public class OrderConfirmationService implements OrderConfirmations {
    private final VatRates rates;
    private final Mailer mailer;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderConfirmationService(VatRates rates, Mailer mailer) {
        this.rates = rates;
        this.mailer = mailer;
    }

    @Override
    public Confirmation confirm(CustomerOrder order) {
        BigDecimal total = calculateTotal(order);
        String body = "Zamowienie " + order.id() + " przyjete. Do zaplaty: " + total.toPlainString() + " zl";
        mailer.send(order.email(), "Potwierdzenie " + order.id(), body);
        return new Confirmation(order.id(), total, body);
    }

    private BigDecimal calculateTotal(CustomerOrder order) {
        BigDecimal total = BigDecimal.ZERO;
        for (OrderItem item : order.items()) {
            BigDecimal net = item.unitNet().multiply(BigDecimal.valueOf(item.quantity()));
            if (rates.rateFor(item.category()).signum() == 0) {
                total = total.add(net);
            } else {
                BigDecimal gross = net.multiply(BigDecimal.ONE.add(rates.rateFor(item.category())));
                total = total.add(gross.setScale(2, RoundingMode.HALF_UP));
            }
        }
        // darmowa dostawa POWYŻEJ 200 zł
        if (total.compareTo(new BigDecimal("200.00")) > 0) {
            return total;
        }
        return total.add(new BigDecimal("14.99"));
    }
}
