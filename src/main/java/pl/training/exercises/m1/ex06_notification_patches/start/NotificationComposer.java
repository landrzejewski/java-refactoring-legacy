package pl.training.exercises.m1.ex06_notification_patches.start;

import pl.training.exercises.m1.ex06_notification_patches.Notifications;

/**
 * Treści powiadomień po kilku latach łatek różnych zespołów (oś czasu: README ćwiczenia).
 * Tu pracujesz; nie zmieniaj tylko konstruktora.
 */
public class NotificationComposer implements Notifications {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public NotificationComposer() {
    }

    @Override
    public String sms(String orderId, String status, boolean english) {
        String text;
        if (orderId.startsWith("PRE")) { // premiera
            text = english ? "Pre-order " + orderId + ": we will ship on release day"
                    : "Przedsprzedaż " + orderId + ": wyślemy w dniu premiery";
        } else {
            text = english ? "Order " + orderId + ": " + status : "Zamówienie " + orderId + ": " + status;
        }
        text = text + " -ShopLegacy";
        if (text.length() > 160) {
            text = text.substring(0, 157) + "...";
        }
        return text;
    }

    @Override
    public String push(String orderId, String status, boolean english) {
        String text = english ? "Order " + orderId + ": " + status : "Zamówienie " + orderId + ": " + status;
        text = text + " -ShopLegacy";
        if (text.length() >= 161) {
            text = text.substring(0, 160 - 3) + "...";
        }
        return text;
    }
}
