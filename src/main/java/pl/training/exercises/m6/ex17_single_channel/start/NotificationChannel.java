package pl.training.exercises.m6.ex17_single_channel.start;

/**
 * Kanał powiadomień zaprojektowany „na przyszłość”: e-mail, SMS, push i webhook.
 * Ma jedną implementację, która obsługuje tylko e-mail.
 */
interface NotificationChannel {
    void sendEmail(String to, String subject, String body);

    void sendSms(String phone, String text);

    void sendPush(String deviceId, String text);

    void sendWebhook(String url, String payload);
}
