package pl.training.exercises.m2.ex01_refund_effects;

/** Baza zwrotów sklepu. Nie zmieniaj. */
public interface ReturnBook {
    /** Zgłoszenie albo {@code null}, gdy go nie ma. */
    ReturnData find(String returnId);

    boolean isRefunded(String returnId);

    void markRefunded(String returnId);
}
