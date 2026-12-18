package pl.training.exercises.m6.ex07_returns_state;

/** Kontrakt ćwiczenia: przez ten interfejs testy rozmawiają ze start i z solution. Nie zmieniaj. */
public interface ReturnOperations {
    void approve();

    void reject(String reason);

    void receive();

    void refund();

    ReturnStatus status();

    /** Powód odrzucenia albo {@code null}, gdy zgłoszenia nie odrzucono. */
    String rejectionReason();
}
