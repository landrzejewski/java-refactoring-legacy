package pl.training.exercises.m2.ex01_refund_effects;

/** Dziennik księgowy: plik czytany co noc przez system finansowo-księgowy. Nie zmieniaj. */
public interface Ledger {
    void append(String line);
}
