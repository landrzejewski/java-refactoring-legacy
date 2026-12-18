package pl.training.workshop.m2.s03_test_points;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

/**
 * Asercje typowe dla testu sprzężonego z implementacją (slajd 2.3). Sprawdzają, JAK kod liczy, a nie CO
 * zwraca na zewnątrz:
 * <ul>
 *   <li>wywołują prywatne {@code calculateTotal} przez refleksję,</li>
 *   <li>liczą wywołania wewnętrznego współpracownika {@link VatRates}.</li>
 * </ul>
 * Obie przestają działać po poprawnej refaktoryzacji - to fałszywe alarmy.
 */
final class ImplementationCoupledChecks {
    private ImplementationCoupledChecks() {
    }

    /** Wywołuje prywatną metodę {@code calculateTotal(CustomerOrder)} przez refleksję. */
    static void privateCalculateTotalReturns(Object service, CustomerOrder order, BigDecimal expected) {
        try {
            Method method = service.getClass().getDeclaredMethod("calculateTotal", CustomerOrder.class);
            method.setAccessible(true);
            assertEquals(expected, method.invoke(service, order));
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("brak prywatnej metody calculateTotal: " + e, e);
        }
    }

    /** Liczy wywołania stawek: „dwa odczyty na pozycję z niezerową stawką”. Kwoty nie sprawdza wcale. */
    static void looksUpRateTwicePerTaxedItem(BiFunction<VatRates, Mailer, OrderConfirmations> factory) {
        List<String> lookups = new ArrayList<>();
        VatRates countingRates = category -> {
            lookups.add(category);
            return TestPointsContractTest.VAT.rateFor(category);
        };
        factory.apply(countingRates, (to, subject, body) -> { }).confirm(TestPointsContractTest.MIXED.order());
        assertEquals(List.of("ELECTRONICS", "ELECTRONICS", "BOOKS", "BOOKS"), lookups);
    }
}
