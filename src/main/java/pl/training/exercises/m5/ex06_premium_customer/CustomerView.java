package pl.training.exercises.m5.ex06_premium_customer;

/** Kontrakt ćwiczenia: klient widziany przez testy. Implementuje go klasa {@code Customer}. Nie zmieniaj go. */
public interface CustomerView {
    String id();

    String name();

    Tier tier();
}
