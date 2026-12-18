package pl.training.exercises.m1.ex03_free_shipping_debt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import pl.training.workshop.m1.s03_debt_register.register.DebtItem;
import pl.training.workshop.m1.s03_debt_register.register.Strategy;

/** Kontrakt ćwiczenia: zgodność obu kopii progu darmowej dostawy i pozycja rejestru długu. */
abstract class FreeShippingContractTest {

    protected abstract ShippingBanner banner();

    protected abstract ShippingCost checkout();

    /** Hook: pozycja rejestru; {@code null}, dopóki nie zostanie uzupełniona. */
    protected abstract DebtItem debtItem();

    /** Łapie zmianę jednej kopii bez drugiej oraz {@code >} zamiast {@code >=} przy wyodrębnianiu progu. */
    @ParameterizedTest(name = "towary {0}: darmowa dostawa = {1}")
    @CsvSource({"199.99, false", "200.00, true", "200.01, true", "0.00, false"})
    @DisplayName("baner i kasa zgadzają się co do darmowej dostawy, także na granicy 200.00")
    void bothCopiesAgree(String goods, boolean free) {
        BigDecimal value = new BigDecimal(goods);
        assertEquals(free, banner().message(value).equals("Masz darmową dostawę!"), "baner");
        assertEquals(free, checkout().cost(value).signum() == 0, "kasa");
    }

    /**
     * Drugi przypadek ma kwotę ze skalą 1: {@code 200.00 - 178.9 = 21.10}, ale {@code 200 - 178.9 = 21.1}.
     * Łapie wyodrębnienie progu z kopii w kasie ({@code "200"}) zamiast z banera ({@code "200.00"}).
     */
    @Test
    @DisplayName("baner podaje brakującą kwotę z dwoma miejscami po przecinku")
    void bannerShowsMissingAmount() {
        assertEquals("Brakuje Ci 21.02 zł do darmowej dostawy", banner().message(new BigDecimal("178.98")));
        assertEquals("Brakuje Ci 21.10 zł do darmowej dostawy", banner().message(new BigDecimal("178.9")));
    }

    @Test
    @DisplayName("kasa: 14.99 poniżej progu, 0.00 od progu")
    void checkoutCosts() {
        assertEquals("14.99", checkout().cost(new BigDecimal("199.99")).toPlainString());
        assertEquals("0.00", checkout().cost(new BigDecimal("200.00")).toPlainString());
    }

    @Nested
    @DisplayName("pozycja rejestru długu (pomijana, dopóki FreeShippingDebt.item() zwraca null)")
    class Register {
        @BeforeEach
        void requireItem() {
            assumeTrue(debtItem() != null, "uzupełnij FreeShippingDebt.item()");
        }

        @Test
        @DisplayName("dowód odsetek wskazuje zgłoszenie SHOP-377")
        void evidencePointsToIncident() {
            assertNotNull(debtItem().evidence());
            assertTrue(debtItem().evidence().contains("SHOP-377"));
        }

        @Test
        @DisplayName("dane z README prowadzą do decyzji SPŁATA")
        void decisionIsRepay() {
            assertEquals(Strategy.REPAY, debtItem().decide());
        }
    }
}
