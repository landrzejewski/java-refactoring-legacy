package pl.training.workshop.m6.s08_observer.step1;

/**
 * Obserwator. Interfejs należy do modułu zamówień: to moduły poczty, magazynu i lojalności zależą od niego,
 * a nie odwrotnie (slajd 6.8, „Wzorzec Obserwator”).
 */
public interface OrderCompletedListener {
    void onCompleted(OrderCompleted event);
}
