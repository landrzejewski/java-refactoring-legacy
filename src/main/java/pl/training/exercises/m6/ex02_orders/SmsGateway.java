package pl.training.exercises.m6.ex02_orders;

/** Bramka SMS - część kontraktu ćwiczenia (w testach zastąpiona atrapą). */
@FunctionalInterface
public interface SmsGateway {

    void send(String phone, String text);
}
