package pl.training.workshop.m6.s09_observer;

/**
 * Port programu lojalnościowego - istniejąca integracja, której nie zmieniamy.
 *
 * <p>W start zna go {@code PaymentService}; po refaktoryzacji zna go tylko obserwator
 * i korzeń kompozycji {@code PaymentServices}. Test podstawia implementację, która zapisuje
 * wywołania do wspólnego logu albo rzuca wyjątek.
 */
public interface LoyaltyProgram {
    void addPoints(String email, int points);
}
