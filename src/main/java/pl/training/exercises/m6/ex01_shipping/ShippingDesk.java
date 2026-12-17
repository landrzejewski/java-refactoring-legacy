package pl.training.exercises.m6.ex01_shipping;

import java.util.List;

/** Punkt wejścia ćwiczenia - część kontraktu. Testy wywołują tylko te metody. */
public interface ShippingDesk {

    /** Wycena u wskazanego przewoźnika. Nieznany przewoźnik, zła waga albo przekroczony limit: {@link IllegalArgumentException}. */
    Quote quote(Parcel parcel);

    /** Oferty wszystkich przewoźników, którzy przyjmą paczkę o tej wadze, od najtańszej. */
    List<Quote> offers(int weightGrams, boolean cashOnDelivery);

    /** Tekst etykiety naklejanej na paczkę. */
    String label(Parcel parcel, String trackingNumber);
}
