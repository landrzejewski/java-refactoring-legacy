package pl.training.exercises.m5.ex06_premium_customer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.Properties;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Program lojalnościowy przed i po usunięciu {@code PremiumCustomer}. Wspólne dla start (Twój kod) i solution. */
abstract class PremiumCustomerContractTest {
    /** Zawartość loyalty.properties na produkcji - kluczami są nazwy klas klientów. */
    private static Properties productionRules() {
        Properties rules = new Properties();
        rules.setProperty("Customer", "1");
        rules.setProperty("PremiumCustomer", "2");
        return rules;
    }

    /** Hook wariantu: {@code new LoyaltyProgram(rules)}. */
    protected abstract LoyaltyOperations newProgram(Properties loyaltyRules);

    private LoyaltyOperations program() {
        return newProgram(productionRules());
    }

    @Test
    @DisplayName("klienci mają właściwe poziomy")
    void customersHaveTiers() {
        assertEquals(Tier.STANDARD, program().standard("K1", "Jan Kowalski").tier());
        assertEquals(Tier.PREMIUM, program().premium("K2", "Ewa Nowak").tier());
    }

    @Nested
    @DisplayName("punkty")
    class Points {
        @Test
        @DisplayName("klient standardowy: 1 punkt za każde pełne 10 zł")
        void standardEarnsSingle() {
            LoyaltyOperations program = program();
            assertEquals(12, program.pointsFor(program.standard("K1", "Jan"), new BigDecimal("129.99")));
        }

        /** Łapie spłaszczenie bez zmiany klucza: {@code getSimpleName()} premium to wtedy „Customer”, czyli mnożnik 1. */
        @Test
        @DisplayName("klient premium: mnożnik 2 z konfiguracji")
        void premiumEarnsDouble() {
            LoyaltyOperations program = program();
            assertEquals(24, program.pointsFor(program.premium("K2", "Ewa"), new BigDecimal("129.99")));
        }

        @Test
        @DisplayName("brak reguły w konfiguracji: wyjątek z kluczem z pliku")
        void missingRuleNamesTheKey() {
            Properties rules = productionRules();
            rules.remove("PremiumCustomer");
            LoyaltyOperations program = newProgram(rules);
            var error = assertThrows(IllegalStateException.class,
                    () -> program.pointsFor(program.premium("K2", "Ewa"), BigDecimal.TEN));
            assertEquals("no loyalty rule for PremiumCustomer", error.getMessage());
        }
    }

    @Nested
    @DisplayName("koszt dostawy")
    class Shipping {
        /** Łapie usunięcie {@code instanceof PremiumCustomer} bez zastąpienia go sprawdzeniem poziomu. */
        @Test
        @DisplayName("premium nie płaci za dostawę nawet przy małym zamówieniu")
        void premiumShipsFree() {
            LoyaltyOperations program = program();
            assertEquals(BigDecimal.ZERO, program.shippingFee(program.premium("K2", "Ewa"), new BigDecimal("19.99")));
        }

        @Test
        @DisplayName("standard płaci 14.99 poniżej 200 zł")
        void standardPaysBelowThreshold() {
            LoyaltyOperations program = program();
            assertEquals(new BigDecimal("14.99"), program.shippingFee(program.standard("K1", "Jan"), new BigDecimal("199.99")));
        }

        @Test
        @DisplayName("standard nie płaci od dokładnie 200 zł")
        void standardFreeFromThreshold() {
            LoyaltyOperations program = program();
            assertEquals(BigDecimal.ZERO, program.shippingFee(program.standard("K1", "Jan"), new BigDecimal("200.00")));
        }
    }
}
