package pl.training.exercises.m9.ex09_notifications_module.start;

import java.util.ArrayList;
import java.util.List;

/**
 * Powiadomienia. Publiczna klasa, z której korzysta też infolinia ({@link #history(String)}).
 * Dane zamówienia i kontakt klienta czyta wprost z cudzych tabel - w importach tego nie widać.
 */
public class NotificationService {

    public void paymentReceived(String orderId) {
        Object[] o = ShopDb.ORDERS.get(orderId);
        Object[] c = ShopDb.CUSTOMERS.get((String) o[1]);
        String subject = "Platnosc za " + orderId + " przyjeta: " + o[2] + " zl";
        Mailer.email((String) c[2], subject);
        ShopDb.NOTIFICATIONS.add(new Object[]{c[0], "EMAIL", c[2], subject});
    }

    /** Wysyłka: SMS, jeśli klient ma telefon, w przeciwnym razie e-mail. */
    public void shipped(String orderId) {
        Object[] o = ShopDb.ORDERS.get(orderId);
        Object[] c = ShopDb.CUSTOMERS.get((String) o[1]);
        String carrier = (boolean) o[4] ? "KURIER-EXPRESS" : "KURIER";
        String text = "Paczka " + orderId + " w drodze (" + carrier + ")";
        if (c[3] != null && !((String) c[3]).isBlank()) {
            Mailer.sms((String) c[3], text);
            ShopDb.NOTIFICATIONS.add(new Object[]{c[0], "SMS", c[3], text});
        } else {
            Mailer.email((String) c[2], text);
            ShopDb.NOTIFICATIONS.add(new Object[]{c[0], "EMAIL", c[2], text});
        }
    }

    public List<String> history(String customerId) {
        List<String> result = new ArrayList<>();
        for (Object[] row : ShopDb.NOTIFICATIONS) {
            if (row[0].equals(customerId)) {
                result.add(row[1] + " " + row[2] + ": " + row[3]);
            }
        }
        return result;
    }
}
