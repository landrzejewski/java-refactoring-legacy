package pl.training.exercises.m8.ex01_rates;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.exercises.m8.ex01_rates.solution.ApiExchangeRates;
import pl.training.exercises.m8.ex01_rates.solution.ExchangeRates;
import pl.training.exercises.m8.ex01_rates.solution.ExchangeService;
import pl.training.exercises.m8.ex01_rates.solution.RateTable;
import pl.training.exercises.m8.ex01_rates.solution.step3.LegacyExchangeRates;
import pl.training.exercises.m8.ex01_rates.solution.step3.RatesProvider;

/**
 * Uruchom tę klasę: grupa Start sprawdza Twój kod, pozostałe grupy - rozwiązanie wzorcowe.
 * SolutionStep3Legacy i SolutionStep3Api to ten sam kontrakt na obu implementacjach za przełącznikiem (stan po kroku 3),
 * a SolutionSwitch to testy samego przełącznika.
 */
class RatesTest {

    @Nested
    class Start extends RatesContract {
        @Override
        protected CurrencyDesk desk() {
            return new pl.training.exercises.m8.ex01_rates.start.ExchangeService();
        }
    }

    @Nested
    class Solution extends RatesContract {
        @Override
        protected CurrencyDesk desk() {
            return new ExchangeService();
        }
    }

    @Nested
    class SolutionStep3Legacy extends RatesContract {
        @Override
        protected CurrencyDesk desk() {
            return new ExchangeService(RatesProvider.from(Map.of(RatesProvider.CONFIG_KEY, "legacy")).create());
        }
    }

    @Nested
    class SolutionStep3Api extends RatesContract {
        @Override
        protected CurrencyDesk desk() {
            return new ExchangeService(RatesProvider.from(Map.of(RatesProvider.CONFIG_KEY, "api")).create());
        }
    }

    @Nested
    class SolutionSwitch {

        @Test
        void legacyProviderIsDefaultWhenConfigIsSilent() {
            assertEquals(RatesProvider.LEGACY, RatesProvider.from(Map.of()));
            assertInstanceOf(LegacyExchangeRates.class, RatesProvider.from(Map.of()).create());
        }

        @Test
        void configSelectsNewProvider() {
            RatesProvider provider = RatesProvider.from(Map.of(RatesProvider.CONFIG_KEY, "api"));

            assertEquals(RatesProvider.API, provider);
            assertInstanceOf(ApiExchangeRates.class, provider.create());
        }

        @Test
        void unknownProviderStopsStartupInsteadOfFallingBack() {
            IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                    () -> RatesProvider.from(Map.of(RatesProvider.CONFIG_KEY, "nbp")));
            assertEquals("Nieznany dostawca kursow: nbp", error.getMessage());
        }

        @Test
        void bothProvidersGiveTheSameTable() {
            RateTable legacy = RatesProvider.LEGACY.create().current();
            RateTable api = RatesProvider.API.create().current();

            assertEquals(legacy.date(), api.date());
            assertEquals(legacy.plnPerUnit().keySet(), api.plnPerUnit().keySet());
            for (String currency : legacy.plnPerUnit().keySet()) {
                assertEquals(0, legacy.plnPer(currency).compareTo(api.plnPer(currency)), currency);
            }
        }

        @Test
        void serviceDependsOnlyOnAbstraction() {
            ExchangeRates fixed = () -> new RateTable(LocalDate.of(2026, 1, 1), Map.of("EUR", new BigDecimal("4.0000")));

            assertEquals("1 EUR = 4.0000 PLN", new ExchangeService(fixed).quote("EUR", "PLN"));
        }
    }
}
