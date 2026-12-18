package pl.training.exercises.finale_returns.start.notifications;

import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.finale_returns.start.returns.ReturnRecord;

/**
 * Powiadomienia e-mail wołane statycznie. Serwer poczty odrzuca adresy w domenie {@code bounce.example}
 * i wtedy zgłasza wyjątek - wołający dowiaduje się o tym w trakcie własnej operacji.
 *
 * <p>Wysłane wiadomości trafiają do statycznej skrzynki {@link #SENT}.
 */
public final class Notifier {
    public static final List<String> SENT = new ArrayList<>();

    private Notifier() {
    }

    public static void returnAccepted(ReturnRecord record) {
        if (record.email().endsWith("@bounce.example")) {
            throw new IllegalStateException("mail server rejected " + record.email());
        }
        SENT.add("to=" + record.email() + " | Zwrot " + record.returnId() + " do zamowienia " + record.orderId()
                + " | " + record.quantity() + " x " + record.sku() + ", zwrot " + record.refund().toPlainString()
                + " zl");
    }

    public static void reset() {
        SENT.clear();
    }
}
