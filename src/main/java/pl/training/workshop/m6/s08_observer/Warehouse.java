package pl.training.workshop.m6.s08_observer;

/** Magazyn: zwolnienie rezerwacji towaru po realizacji zamówienia. */
public interface Warehouse {
    void release(String reservationId);
}
