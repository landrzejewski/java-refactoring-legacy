package pl.training.workshop.m2.s05_test_doubles.start;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.workshop.m2.s05_test_doubles.Cart;
import pl.training.workshop.m2.s05_test_doubles.CartLine;
import pl.training.workshop.m2.s05_test_doubles.Checkout;
import pl.training.workshop.m2.s05_test_doubles.MailSender;
import pl.training.workshop.m2.s05_test_doubles.Order;
import pl.training.workshop.m2.s05_test_doubles.OrderId;
import pl.training.workshop.m2.s05_test_doubles.OrderRepository;
import pl.training.workshop.m2.s05_test_doubles.PaymentGateway;
import pl.training.workshop.m2.s05_test_doubles.TaxRates;

/**
 * Start: finalizacja zamówienia ze slajdu 2.5 („Obiekty zastępcze w jednym teście”).
 *
 * <p>Cena liczona w metodzie, potem obciążenie, zapis i mail. Kwotę do maila metoda odczytuje ponownie
 * z repozytorium - pozostałość po dawnej wersji, w której repozytorium zaokrąglało kwoty.
 */
public class CheckoutService implements Checkout {
    private final TaxRates rates;
    private final OrderRepository orders;
    private final MailSender mails;
    private final PaymentGateway payments;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CheckoutService(TaxRates rates, OrderRepository orders, MailSender mails, PaymentGateway payments) {
        this.rates = rates;
        this.orders = orders;
        this.mails = mails;
        this.payments = payments;
    }

    @Override
    public OrderId checkout(Cart cart, String card, String email) {
        BigDecimal net = BigDecimal.ZERO;
        for (CartLine line : cart.lines()) {
            net = net.add(line.unitNet().multiply(BigDecimal.valueOf(line.quantity())));
        }
        BigDecimal total = net.add(net.multiply(rates.rateFor(cart.country()))).setScale(2, RoundingMode.HALF_UP);
        payments.charge(card, total);
        OrderId id = orders.nextId();
        orders.save(new Order(id, email, total));
        BigDecimal saved = orders.find(id).total();
        mails.send(email, "Zamowienie " + id.value(), "Dziekujemy! Pobralismy " + saved.toPlainString() + " zl.");
        return id;
    }
}
