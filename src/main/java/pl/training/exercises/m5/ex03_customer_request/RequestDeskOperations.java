package pl.training.exercises.m5.ex03_customer_request;

import java.util.Optional;

/** Kontrakt ćwiczenia: biuro obsługi zgłoszeń. Konstruktor {@code RequestDesk()} - nie zmieniaj go. */
public interface RequestDeskOperations {
    void submit(RequestForm form);

    /** Zdejmuje z kolejki następne zgłoszenie: najpierw reklamacje, potem zwroty, w każdej grupie według kolejności. */
    Optional<String> takeNext();
}
