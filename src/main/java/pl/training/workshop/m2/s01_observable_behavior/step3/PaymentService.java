package pl.training.workshop.m2.s01_observable_behavior.step3;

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
 * Krok 3: Extract Class - treść i wysyłka potwierdzenia przechodzą do {@link ReceiptMailer}.
 *
 * <p>Metoda {@link #pay(String)} czyta się teraz jak lista skutków w kolejności, która należy do kontraktu:
 * sprawdzenie klienta, obciążenie, potwierdzenie, oznaczenie jako opłacone, wiersz eksportu. Zmienił się
 * podział kodu na klasy (struktura), kolejność skutków została ta sama (zachowanie).
 */
public class PaymentService implements Payments {
    private static final BigDecimal VAT = new BigDecimal("1.23");

    private final OrderBook book;
    private final PaymentGateway gateway;
    private final ReceiptMailer receipts;
    private final List<PaymentRow> rows = new ArrayList<>();

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public PaymentService(OrderBook book, PaymentGateway gateway, Mailer mailer) {
        this.book = book;
        this.gateway = gateway;
        this.receipts = new ReceiptMailer(mailer);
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
        receipts.send(email, orderId, gross);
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

    @Override
    public String exportCsv() {
        StringBuilder csv = new StringBuilder(PaymentRow.header()).append('\n');
        for (PaymentRow row : rows) {
            csv.append(row.orderId).append(';').append(row.totalGross.toPlainString()).append('\n');
        }
        return csv.toString();
    }
}
