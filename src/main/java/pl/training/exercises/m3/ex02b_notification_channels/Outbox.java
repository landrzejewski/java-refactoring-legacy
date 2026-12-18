package pl.training.exercises.m3.ex02b_notification_channels;

/** Port wysyłki: dostarcza gotową treść danym kanałem. Testy podstawiają dublera. Nie zmieniaj. */
public interface Outbox {
    void deliver(String channel, String recipient, String body);
}
