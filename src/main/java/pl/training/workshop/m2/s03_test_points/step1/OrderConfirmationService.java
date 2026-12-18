package pl.training.workshop.m2.s03_test_points.step1;

import java.math.BigDecimal;

import pl.training.workshop.m2.s03_test_points.Confirmation;
import pl.training.workshop.m2.s03_test_points.CustomerOrder;
import pl.training.workshop.m2.s03_test_points.Mailer;
import pl.training.workshop.m2.s03_test_points.OrderConfirmations;
import pl.training.workshop.m2.s03_test_points.VatRates;

/**
 * Krok 1: Extract Class - reguła ceny przechodzi do {@link OrderTotalCalculator}.
 *
 * <p>Prywatne {@code calculateTotal} zostaje na razie jako delegat, żeby ten krok zmieniał jedną rzecz.
 * Nowa klasa jest nowym, węższym miejscem testowania dla przyszłych testów reguły ceny.
 */
public class OrderConfirmationService implements OrderConfirmations {
    private final OrderTotalCalculator totals;
    private final Mailer mailer;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderConfirmationService(VatRates rates, Mailer mailer) {
        this.totals = new OrderTotalCalculator(rates);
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
        return totals.total(order);
    }
}
