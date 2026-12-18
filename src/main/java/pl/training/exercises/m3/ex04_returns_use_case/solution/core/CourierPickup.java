package pl.training.exercises.m3.ex04_returns_use_case.solution.core;

/** Port wyjściowy: zamówienie odbioru paczki. Zwraca numer zlecenia. */
public interface CourierPickup {
    String schedule(String address, String returnId);
}
