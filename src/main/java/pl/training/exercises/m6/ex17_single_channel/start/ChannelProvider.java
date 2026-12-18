package pl.training.exercises.m6.ex17_single_channel.start;

import pl.training.exercises.m6.ex17_single_channel.Mailer;

/** Dostawca kanału: zawsze zwraca kanał e-mail. Żadnej reguły wyboru. */
final class ChannelProvider {
    private ChannelProvider() {
    }

    static NotificationChannel channelFor(Mailer mailer) {
        return new EmailChannel(mailer);
    }
}
