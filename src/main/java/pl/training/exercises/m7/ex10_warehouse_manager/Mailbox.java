package pl.training.exercises.m7.ex10_warehouse_manager;

/** Poczta do dostawców. Kontrakt, nie zmieniaj. */
public interface Mailbox {
    void send(String to, String subject, String body);
}
