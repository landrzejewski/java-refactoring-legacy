package pl.training.exercises.m2.ex06_shipping_fee_mutants;

import java.math.BigDecimal;
import java.util.List;

/**
 * Przypadki testowe opłaty za dostawę. {@link #STARTER} to cztery przypadki, od których zaczynasz ćwiczenie:
 * dają 100% pokrycia linii i gałęzi, a mimo to trzy z pięciu mutantów przeżywają. {@link #FULL} to wzorcowa odpowiedź - nie podglądaj, zanim
 * nie spróbujesz sam.
 */
final class ShippingFeeCases {
    record FeeCase(String name, String orderValue, double weightKg, String expected) {
        BigDecimal value() {
            return new BigDecimal(orderValue);
        }

        BigDecimal expectedFee() {
            return new BigDecimal(expected);
        }
    }

    private ShippingFeeCases() {
    }

    static final List<FeeCase> STARTER = List.of(
            new FeeCase("małe zamówienie, lekka paczka", "100.00", 2.0, "14.99"),
            new FeeCase("małe zamówienie, średnia paczka", "100.00", 10.0, "24.99"),
            new FeeCase("małe zamówienie, ciężka paczka", "100.00", 30.0, "49.99"),
            new FeeCase("duże zamówienie: darmowa", "300.00", 2.0, "0.00"));

    static final List<FeeCase> FULL = List.of(
            new FeeCase("199.99: jeszcze płatna", "199.99", 2.0, "14.99"),
            new FeeCase("200.00: już darmowa (próg włącznie)", "200.00", 2.0, "0.00"),
            new FeeCase("dokładnie 5 kg: lekka", "100.00", 5.0, "14.99"),
            new FeeCase("5.1 kg: średnia", "100.00", 5.1, "24.99"),
            new FeeCase("dokładnie 20 kg: średnia", "100.00", 20.0, "24.99"),
            new FeeCase("20.5 kg: ciężka", "100.00", 20.5, "49.99"),
            new FeeCase("ciężka, ale darmowa od 200", "250.00", 30.0, "0.00"));
}
