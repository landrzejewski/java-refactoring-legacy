package pl.training.exercises.m1.ex06_notification_patches.solution;

import pl.training.exercises.m1.ex06_notification_patches.Notifications;

/** Rozwiązanie: przedsprzedaż u właściciela, podpis i limit w jednej regule. Parametr-flaga {@code english} zostaje. */
public class NotificationComposer implements Notifications {
    private final PreorderPolicy preorders = new PreorderPolicy();

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public NotificationComposer() {
    }

    @Override
    public String sms(String orderId, String status, boolean english) {
        String text = preorders.message(orderId, english).orElseGet(() -> statusText(orderId, status, english));
        return MessageLimit.signAndFit(text);
    }

    @Override
    public String push(String orderId, String status, boolean english) {
        return MessageLimit.signAndFit(statusText(orderId, status, english));
    }

    private static String statusText(String orderId, String status, boolean english) {
        return english ? "Order " + orderId + ": " + status : "Zamówienie " + orderId + ": " + status;
    }
}
