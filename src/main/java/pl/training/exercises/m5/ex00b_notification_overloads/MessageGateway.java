package pl.training.exercises.m5.ex00b_notification_overloads;

/** Bramka wiadomości. {@code channel} to {@code "email"} albo {@code "sms"}. W testach zapisuje dostarczenia. */
public interface MessageGateway {
    void deliver(String channel, String recipient, String text);
}
