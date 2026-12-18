package pl.training.workshop.m4.s10_encapsulatefield.step1;

/**
 * Kasa po kroku 1: IDE przepisało każdy odczyt r.status na r.getStatus(), a każde przypisanie
 * na r.setStatus(...). Warunki i zachowanie są takie same jak w start.
 */
public final class BoxOffice {
    public void pay(Reservation r) {
        if (r.getStatus().equals("NEW")) {
            r.setStatus("PAID");
        }
    }

    public void checkIn(Reservation r) {
        if (r.getStatus().equals("PAID")) {
            r.setStatus("USED");
        }
    }

    public void cancel(Reservation r) {
        if (r.getStatus().equals("NEW") || r.getStatus().equals("PAID")) {
            r.setStatus("CANCELLED");
        }
    }

    public void expire(Reservation r) {
        if (r.getStatus().equals("NEW")) {
            r.setStatus("EXPIRED");
        }
    }

    /** Wejście gościa kierownika - "na skróty", bez płatności i bez sprawdzania statusu. */
    public void guestEntry(Reservation r) {
        r.setStatus("USED");
    }
}
