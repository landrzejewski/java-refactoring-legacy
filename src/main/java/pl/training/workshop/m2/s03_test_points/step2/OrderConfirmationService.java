package pl.training.workshop.m2.s03_test_points.step2;

import java.math.BigDecimal;

import pl.training.workshop.m2.s03_test_points.Confirmation;
import pl.training.workshop.m2.s03_test_points.CustomerOrder;
import pl.training.workshop.m2.s03_test_points.Mailer;
import pl.training.workshop.m2.s03_test_points.OrderConfirmations;
import pl.training.workshop.m2.s03_test_points.VatRates;

/**
 * Krok 2: bez zmian w tej klasie - Extract Variable dzieje się w {@link OrderTotalCalculator}.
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
