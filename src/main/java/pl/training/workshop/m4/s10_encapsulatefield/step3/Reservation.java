package pl.training.workshop.m4.s10_encapsulatefield.step3;

/**
 * Krok 3 (ŚWIADOMA ZMIANA ZACHOWANIA, osobny commit, to już nie refaktoryzacja):
 * operacje pilnują niezmiennika.
 *
 * <p>Co się zmieniło: każda operacja woła moveTo z listą statusów, z których przejście jest dozwolone.
 * Niedozwolone przejście rzuca IllegalStateException, zamiast być cicho ignorowane,
 * a gość może wejść tylko na rezerwację NEW albo PAID.
 *
 * <p>Dlaczego osobno: zmieniają się akceptowane operacje i wyjątki, więc to decyzja biznesu
 * z nowymi oczekiwaniami w teście (step3RejectsIllegalTransitions). Dzięki krokom 1 i 2
 * ta zmiana dotyczy jednej klasy, a nie wszystkich klientów pola.
 */
public final class Reservation {
    private String status = "NEW";

    public String status() {
        return status;
    }

    public void pay() {
        moveTo("PAID", "NEW");
    }

    public void checkIn() {
        moveTo("USED", "PAID");
    }

    public void cancel() {
        moveTo("CANCELLED", "NEW", "PAID");
    }

    public void expire() {
        moveTo("EXPIRED", "NEW");
    }

    public void admitGuestWithoutPayment() {
        moveTo("USED", "NEW", "PAID");
    }

    private void moveTo(String target, String... allowedFrom) {
        for (String allowed : allowedFrom) {
            if (status.equals(allowed)) {
                status = target;
                return;
            }
        }
        throw new IllegalStateException("Niedozwolone przejscie " + status + " -> " + target);
    }
}
