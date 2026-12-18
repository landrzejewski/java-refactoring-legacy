package pl.training.exercises.m3.ex03_loyalty_account;

/** Za mało punktów na koncie lojalnościowym. Kontrakt ćwiczenia - nie zmieniaj. */
public class NotEnoughPoints extends RuntimeException {
    public NotEnoughPoints(int balance, int requested) {
        super("not enough points: have " + balance + ", want " + requested);
    }
}
