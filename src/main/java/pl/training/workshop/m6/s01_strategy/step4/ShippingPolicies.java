package pl.training.workshop.m6.s01_strategy.step4;

import java.math.BigDecimal;

/**
 * Jedno miejsce wyboru strategii (slajd 6.1, mechanika, punkt 5). Nowa metoda dostawy to nowa strategia
 * i jedna gałąź tutaj - kasa się nie zmienia.
 *
 * <p>Strategie są bezstanowe albo niezmienne, więc wybór zwraca współdzielone instancje.
 */
final class ShippingPolicies {
    private static final BigDecimal COURIER_FEE = new BigDecimal("14.99");
    private static final BigDecimal LOCKER_FEE = new BigDecimal("9.99");
    private static final BigDecimal FREE_LIMIT = new BigDecimal("200.00");

    private static final ShippingPolicy COURIER = order -> COURIER_FEE;
    private static final ShippingPolicy PARCEL_LOCKER = new ParcelLockerShipping(FREE_LIMIT, LOCKER_FEE);
    private static final ShippingPolicy PICKUP = order -> BigDecimal.ZERO;

    private ShippingPolicies() {
    }

    /**
     * Strategia dla nazwy metody z formularza. Wielkość liter ma znaczenie, a {@code null} kończy się
     * {@link NullPointerException} - tak jak {@code method.equals(...)} w start.
     */
    static ShippingPolicy forMethod(String method) {
        return switch (method) {
            case "COURIER" -> COURIER;
            case "PARCEL_LOCKER" -> PARCEL_LOCKER;
            case "PICKUP" -> PICKUP;
            default -> throw new IllegalArgumentException("unknown method: " + method);
        };
    }
}
