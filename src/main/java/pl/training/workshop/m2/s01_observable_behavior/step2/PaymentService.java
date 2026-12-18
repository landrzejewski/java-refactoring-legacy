package pl.training.workshop.m2.s01_observable_behavior.step2;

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
 * Krok 2: Extract Method - obliczenie kwoty brutto ma własną nazwę {@link #computeGross(OrderData)}.
 *
 * <p>Kolejność obliczeń i zaokrąglenie zostają te same: najpierw suma netto pozycji, potem jedno
 * mnożenie przez VAT i jedno zaokrąglenie. Zaokrąglanie każdej pozycji osobno byłoby zmianą wyniku
 * o grosz (slajd 2.1: „poprawienie zaokrąglenia nie jest refaktoryzacją”).
 */
public class PaymentService implements Payments {
    private static final BigDecimal VAT = new BigDecimal("1.23");

    private final OrderBook book;
    private final PaymentGateway gateway;
    private final Mailer mailer;
    private final List<PaymentRow> rows = new ArrayList<>();

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public PaymentService(OrderBook book, PaymentGateway gateway, Mailer mailer) {
        this.book = book;
        this.gateway = gateway;
        this.mailer = mailer;
    }

    @Override
    public BigDecimal pay(String orderId) {
        OrderData order = book.order(orderId);
        String email = book.customerEmail(order.customerId());
        if (email == null) {
            throw new UnknownCustomerException("Unknown customer: " + order.customerId());
        }
        BigDecimal gross = computeGross(order);
        gateway.charge(orderId, gross);
        sendReceipt(email, orderId, gross);
        book.markPaid(orderId);
        rows.add(new PaymentRow(orderId, gross));
        return gross;
    }

    private BigDecimal computeGross(OrderData order) {
        BigDecimal net = BigDecimal.ZERO;
        for (OrderLine line : order.lines()) {
            net = net.add(line.unitNet().multiply(BigDecimal.valueOf(line.quantity())));
        }
        return net.multiply(VAT).setScale(2, RoundingMode.HALF_UP);
    }

    private void sendReceipt(String email, String orderId, BigDecimal gross) {
        // %.2f bez Locale: separator dziesiętny zależy od ustawień regionalnych serwera
        mailer.send(email, "Platnosc " + orderId,
                "Otrzymalismy " + String.format("%.2f", gross) + " zl za zamowienie " + orderId);
    }

    @Override
    public String exportCsv() {
        StringBuilder csv = new StringBuilder(PaymentRow.header()).append('\n');
        for (PaymentRow row : rows) {
            csv.append(row.orderId).append(';').append(row.totalGross.toPlainString()).append('\n');
        }
        return csv.toString();
    }
}
