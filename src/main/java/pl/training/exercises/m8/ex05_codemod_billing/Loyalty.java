package pl.training.exercises.m8.ex05_codemod_billing;

/** Program lojalnościowy. Metoda {@code charge} ma tę samą nazwę i kształt co w {@link Billing}, ale to inna klasa. */
public interface Loyalty {
    void charge(String account, int points, boolean notify, boolean expiring);
}
