package pl.training.exercises.m6.ex02_orders;

/** Dziennik audytu - część kontraktu ćwiczenia (w testach zastąpiony atrapą). */
@FunctionalInterface
public interface AuditLog {

    void record(String entry);
}
