package pl.training.workshop.m2.s01_observable_behavior.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m2.s01_observable_behavior.Mailer;
import pl.training.workshop.m2.s01_observable_behavior.OrderBook;
import pl.training.workshop.m2.s01_observable_behavior.OrderData;
import pl.training.workshop.m2.s01_observable_behavior.OrderLine;
import pl.training.workshop.m2.s01_observable_behavior.PaymentGateway;
import pl.training.workshop.m2.s01_observable_behavior.Payments;
import pl.training.workshop.m2.s01_observable_behavior.UnknownCustomerException;

/**
 * Start: płatność za zamówienie w jednej metodzie z jednoliterowymi nazwami.
 *
 * <p>Metoda ma sześć rodzajów skutków obserwowalnych (slajd 2.1): zwraca kwotę, zgłasza wyjątek dla
 * nieznanego klienta, zmienia stan zamówienia, rozmawia z bramką i pocztą W OKREŚLONEJ KOLEJNOŚCI,
 * zapisuje wiersz eksportu z nagłówkiem z nazw pól i formatuje kwotę według domyślnych ustawień
 * regionalnych. Refaktoryzacja nie może zmienić żadnego z nich.
 */
public class PaymentService implements Payments {
    private static final BigDecimal VAT = new BigDecimal("1.23");

    private final OrderBook b;
    private final PaymentGateway gw;
    private final Mailer m;
    private final List<PaymentRow> rows = new ArrayList<>();

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public PaymentService(OrderBook book, PaymentGateway gateway, Mailer mailer) {
        this.b = book;
        this.gw = gateway;
        this.m = mailer;
    }

    @Override
    public BigDecimal pay(String orderId) {
        OrderData o = b.order(orderId);
        String e = b.customerEmail(o.customerId());
        if (e == null) {
            throw new UnknownCustomerException("Unknown customer: " + o.customerId());
        }
        BigDecimal t = BigDecimal.ZERO;
        for (OrderLine l : o.lines()) {
            t = t.add(l.unitNet().multiply(BigDecimal.valueOf(l.quantity())));
        }
        t = t.multiply(VAT).setScale(2, RoundingMode.HALF_UP);
        gw.charge(orderId, t);
        doIt(e, orderId, t);
        b.markPaid(orderId);
        rows.add(new PaymentRow(orderId, t));
        return t;
    }

    private void doIt(String e, String id, BigDecimal t) {
        // %.2f bez Locale: separator dziesiętny zależy od ustawień regionalnych serwera
        m.send(e, "Platnosc " + id, "Otrzymalismy " + String.format("%.2f", t) + " zl za zamowienie " + id);
    }

    @Override
    public String exportCsv() {
        StringBuilder sb = new StringBuilder(PaymentRow.header()).append('\n');
        for (PaymentRow r : rows) {
            sb.append(r.orderId).append(';').append(r.totalGross.toPlainString()).append('\n');
        }
        return sb.toString();
    }
}
