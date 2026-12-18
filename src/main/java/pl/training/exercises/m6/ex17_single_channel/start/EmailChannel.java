package pl.training.exercises.m6.ex17_single_channel.start;

import pl.training.exercises.m6.ex17_single_channel.Mailer;

/** Jedyna implementacja kanału. Trzy z czterech metod zgłaszają {@code UnsupportedOperationException}. */
class EmailChannel implements NotificationChannel {
    private final Mailer mailer;

    EmailChannel(Mailer mailer) {
        this.mailer = mailer;
    }

    @Override
    public void sendEmail(String to, String subject, String body) {
        mailer.send(to, subject, body);
    }

    @Override
    public void sendSms(String phone, String text) {
        throw new UnsupportedOperationException("email channel cannot send sms");
    }

    @Override
    public void sendPush(String deviceId, String text) {
        throw new UnsupportedOperationException("email channel cannot send push");
    }

    @Override
    public void sendWebhook(String url, String payload) {
        throw new UnsupportedOperationException("email channel cannot call webhooks");
    }
}
