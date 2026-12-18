package pl.training.exercises.m3.ex02b_notification_channels.solution;

final class EmailChannel implements NotificationChannel {
    @Override
    public int maxLength() {
        return 2000;
    }

    @Override
    public String format(String message) {
        return "Sklep ShopLegacy\n\n" + message;
    }
}
