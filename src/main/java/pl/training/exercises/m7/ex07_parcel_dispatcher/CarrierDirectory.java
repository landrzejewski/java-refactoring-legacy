package pl.training.exercises.m7.ex07_parcel_dispatcher;

/** Katalog przewoźników: kto obsługuje dany kod pocztowy. Zwraca {@code null}, gdy nikt. Nie zmieniaj. */
public interface CarrierDirectory {
    String carrierFor(String postalCode);
}
