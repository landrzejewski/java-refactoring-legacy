package pl.training.exercises.m3.ex02b_notification_channels.solution;

final class SmsChannel implements NotificationChannel {
    @Override
    public int maxLength() {
        return 160;
    }

    @Override
    public String format(String message) {
        return "SHOP: " + message;
    }
}
