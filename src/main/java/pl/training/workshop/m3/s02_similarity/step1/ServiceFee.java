package pl.training.workshop.m3.s02_similarity.step1;

/**
 * Krok 1: po Inline Method z {@code ServiceFee} zostało tylko wyliczenie {@link Kind}, bo warunki w
 * obu wywołujących jeszcze się do niego odwołują. Usuniemy je w kroku 2, gdy znikną te warunki.
 */
public final class ServiceFee {
    public enum Kind { ONLINE_BOOKING, REFUND }

    private ServiceFee() {
    }
}
