package pl.training.exercises.m5.ex03_customer_request.solution;

import java.time.LocalDate;

import pl.training.exercises.m5.ex03_customer_request.ServiceRequest;

/**
 * Rozwiązanie: zgłoszenie klienta - pojęcie z dziedziny, wspólny przodek zwrotu i reklamacji.
 *
 * <p>Pola są prywatne i ustawiane przez {@code super(...)}. Konstruktor nie woła metod nadpisywalnych:
 * {@code prefix()} jest wołane przy każdym {@code reference()}, bo w konstruktorze pole {@code warranty}
 * reklamacji nie ma jeszcze wartości.
 */
public abstract class CustomerRequest implements ServiceRequest {
    private static final int RESPONSE_DAYS = 14;

    private final String id;
    private final LocalDate submittedOn;

    protected CustomerRequest(String id, LocalDate submittedOn) {
        this.id = id;
        this.submittedOn = submittedOn;
    }

    public String id() {
        return id;
    }

    public LocalDate submittedOn() {
        return submittedOn;
    }

    @Override
    public final String reference() {
        return prefix() + "/" + id;
    }

    @Override
    public final boolean isOverdue(LocalDate today) {
        return today.isAfter(submittedOn.plusDays(RESPONSE_DAYS));
    }

    /** Czy zgłoszenie obsługuje się przed innymi (zastępuje osobne przeciążenie {@code register}). */
    public abstract boolean handledFirst();

    protected abstract String prefix();
}
