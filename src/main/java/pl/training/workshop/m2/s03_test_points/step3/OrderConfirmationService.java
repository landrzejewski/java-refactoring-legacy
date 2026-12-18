package pl.training.workshop.m2.s03_test_points.step3;

import java.math.BigDecimal;

import pl.training.workshop.m2.s03_test_points.Confirmation;
import pl.training.workshop.m2.s03_test_points.CustomerOrder;
import pl.training.workshop.m2.s03_test_points.Mailer;
import pl.training.workshop.m2.s03_test_points.OrderConfirmations;
import pl.training.workshop.m2.s03_test_points.VatRates;

/**
 * Krok 3: Inline Method - prywatny delegat {@code calculateTotal} znika, {@code confirm} woła kalkulator.
 *
 * <p>Publiczne miejsce testowania ({@link #confirm(CustomerOrder)}) nie zmieniło się w żadnym kroku, więc
 * testy zachowania przeszły bez zmian. Test wywołujący prywatne {@code calculateTotal} przez refleksję
 * właśnie przestał działać, choć zachowanie jest to samo (fałszywy alarm, slajd 2.3).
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
        BigDecimal total = totals.total(order);
        String body = "Zamowienie " + order.id() + " przyjete. Do zaplaty: " + total.toPlainString() + " zl";
        mailer.send(order.email(), "Potwierdzenie " + order.id(), body);
        return new Confirmation(order.id(), total, body);
    }
}
