package pl.training.exercises.m3.ex02b_notification_channels.solution;

/** Nowy kanał (nowa funkcja, nie refaktoryzacja): jedna klasa i jedna linia rejestracji w {@code Notifier}. */
final class PushChannel implements NotificationChannel {
    @Override
    public int maxLength() {
        return 100;
    }

    @Override
    public String format(String message) {
        return "[ShopLegacy] " + message;
    }
}
