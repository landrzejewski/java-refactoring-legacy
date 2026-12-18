package pl.training.workshop.m2.s05_test_doubles.step2;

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
 * Krok 2: usunięcie zbędnego ponownego odczytu - mail dostaje kwotę, którą metoda właśnie zapisała.
 *
 * <p>Ruch jest bezpieczny dzięki testowi kontraktowemu repozytorium ({@code OrderRepositoryContract}):
 * na fake'u i na {@code FileOrderRepository} {@code find} zwraca dokładnie zapisane zamówienie, z tą samą
 * kwotą. Bez tego testu nie byłoby wiadomo, czy któraś implementacja nie zmienia kwoty przy zapisie.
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
        mails.send(email, "Zamowienie " + id.value(), "Dziekujemy! Pobralismy " + total.toPlainString() + " zl.");
        return id;
    }
}
