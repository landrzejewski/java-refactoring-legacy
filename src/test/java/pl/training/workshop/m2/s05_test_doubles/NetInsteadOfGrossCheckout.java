package pl.training.workshop.m2.s05_test_doubles;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Błędna wersja serwisu (regresja): obciąża kartę kwotą brutto, ale ZAPISUJE kwotę netto.
 * Wywołania i ich kolejność są takie jak w start.
 */
final class NetInsteadOfGrossCheckout implements Checkout {
    private final TaxRates rates;
    private final OrderRepository orders;
    private final MailSender mails;
    private final PaymentGateway payments;

    NetInsteadOfGrossCheckout(TaxRates rates, OrderRepository orders, MailSender mails, PaymentGateway payments) {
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
        orders.save(new Order(id, email, net));                   // BŁĄD: netto zamiast brutto
        BigDecimal saved = orders.find(id).total();
        mails.send(email, "Zamowienie " + id.value(), "Dziekujemy! Pobralismy " + saved.toPlainString() + " zl.");
        return id;
    }
}
