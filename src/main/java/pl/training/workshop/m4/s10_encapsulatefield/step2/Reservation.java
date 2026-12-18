package pl.training.workshop.m4.s10_encapsulatefield.step2;

/**
 * Krok 2: operacje domenowe zamiast settera (Extract Method i Move Method z BoxOffice,
 * potem Remove Setting Method), a getStatus zmienia nazwę na status (Rename).
 *
 * <p>Co się zmieniło: warunki z kasy przeszły tutaj 1:1 jako pay, checkIn, cancel, expire, a zapis
 * z guestEntry jako admitGuestWithoutPayment. Nazwa mówi wprost, że to obejście płatności.
 * Setter zniknął, bo nikt go już nie używa.
 *
 * <p>Bez zmian: zachowanie, także dziwne. Niedozwolone przejście nadal jest cicho ignorowane, a gość
 * nadal wchodzi na anulowaną rezerwację. Tu kończy się refaktoryzacja. Krok 3 to zmiana zachowania.
 */
public final class Reservation {
    private String status = "NEW";

    public String status() {
        return status;
    }

    public void pay() {
        if (status.equals("NEW")) {
            status = "PAID";
        }
    }

    public void checkIn() {
        if (status.equals("PAID")) {
            status = "USED";
        }
    }

    public void cancel() {
        if (status.equals("NEW") || status.equals("PAID")) {
            status = "CANCELLED";
        }
    }

    public void expire() {
        if (status.equals("NEW")) {
            status = "EXPIRED";
        }
    }

    public void admitGuestWithoutPayment() {
        status = "USED";
    }
}
