package pl.training.workshop.m2.s05_test_doubles.step1;

import java.math.BigDecimal;

import pl.training.workshop.m2.s05_test_doubles.Cart;
import pl.training.workshop.m2.s05_test_doubles.Checkout;
import pl.training.workshop.m2.s05_test_doubles.MailSender;
import pl.training.workshop.m2.s05_test_doubles.Order;
import pl.training.workshop.m2.s05_test_doubles.OrderId;
import pl.training.workshop.m2.s05_test_doubles.OrderRepository;
import pl.training.workshop.m2.s05_test_doubles.PaymentGateway;
import pl.training.workshop.m2.s05_test_doubles.TaxRates;

/**
 * Krok 1: Extract Class - cenę liczy {@link OrderPricing}.
 *
 * <p>Test w rolach ze slajdu (stub, fake, szpieg, mock płatności) przechodzi bez zmian. Przemockowany test,
 * który oczekiwał dokładnie jednego wywołania {@code rateFor}, pęka - choć klient nie widzi żadnej różnicy.
 */
public class CheckoutService implements Checkout {
    private final OrderPricing pricing;
    private final OrderRepository orders;
    private final MailSender mails;
    private final PaymentGateway payments;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CheckoutService(TaxRates rates, OrderRepository orders, MailSender mails, PaymentGateway payments) {
        this.pricing = new OrderPricing(rates);
        this.orders = orders;
        this.mails = mails;
        this.payments = payments;
    }

    @Override
    public OrderId checkout(Cart cart, String card, String email) {
        BigDecimal total = pricing.total(cart);
        payments.charge(card, total);
        OrderId id = orders.nextId();
        orders.save(new Order(id, email, total));
        BigDecimal saved = orders.find(id).total();
        mails.send(email, "Zamowienie " + id.value(), "Dziekujemy! Pobralismy " + saved.toPlainString() + " zl.");
        return id;
    }
}
