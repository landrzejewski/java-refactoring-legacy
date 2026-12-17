package pl.training.exercises.m6.ex02_orders;

/** Wysyłka e-maili - część kontraktu ćwiczenia (w testach zastąpiona atrapą). */
@FunctionalInterface
public interface Mailer {

    void send(String email, String text);
}
