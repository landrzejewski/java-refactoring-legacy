package pl.training.workshop.m4.s10_encapsulatefield.step3;

/**
 * Kasa od kroku 2: tylko wywołuje operacje rezerwacji i nie zna żadnego statusu.
 * Reguły przejść mają jednego właściciela (Reservation), więc kolejne kroki nie dotykają już kasy.
 */
public final class BoxOffice {
    public void pay(Reservation r) {
        r.pay();
    }

    public void checkIn(Reservation r) {
        r.checkIn();
    }

    public void cancel(Reservation r) {
        r.cancel();
    }

    public void expire(Reservation r) {
        r.expire();
    }

    public void guestEntry(Reservation r) {
        r.admitGuestWithoutPayment();
    }
}
