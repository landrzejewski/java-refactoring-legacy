package pl.training.exercises.m8.ex02_quotes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.exercises.m8.ex02_quotes.solution.DiscrepancyReport;
import pl.training.exercises.m8.ex02_quotes.solution.QuoteDesk;
import pl.training.exercises.m8.ex02_quotes.solution.Route;

/**
 * Uruchom tę klasę: grupa Start sprawdza Twój kod, pozostałe grupy - rozwiązanie wzorcowe.
 * SolutionRouting to testy samej fasady (trasy i weryfikacja w cieniu) na sztucznych implementacjach,
 * a SolutionParallelRun przepuszcza prawdziwe paczki przez cień i oczekuje pustego raportu rozbieżności.
 */
class QuotesTest {

    @Nested
    class Start extends QuotesContract {
        @Override
        protected QuoteService quotes() {
            return new pl.training.exercises.m8.ex02_quotes.start.QuoteDesk();
        }
    }

    @Nested
    class Solution extends QuotesContract {
        @Override
        protected QuoteService quotes() {
            return new QuoteDesk();
        }
    }

    @Nested
    class SolutionRouting {

        private static final Shipment PARCEL = new Shipment("PARCEL", 2000, 40, 30, 20, null);

        private final AtomicInteger legacyCalls = new AtomicInteger();
        private final AtomicInteger modernCalls = new AtomicInteger();
        private final DiscrepancyReport report = new DiscrepancyReport();

        private QuoteService answering(String price, AtomicInteger calls) {
            return shipment -> {
                calls.incrementAndGet();
                return new BigDecimal(price);
            };
        }

        private QuoteDesk desk(Route parcelRoute, QuoteService modern) {
            return new QuoteDesk(answering("10.00", legacyCalls), modern, Map.of("PARCEL", parcelRoute), report);
        }

        @Test
        void legacyRouteDoesNotTouchNewCode() {
            assertEquals(new BigDecimal("10.00"), desk(Route.LEGACY, answering("11.00", modernCalls)).quote(PARCEL));
            assertEquals(1, legacyCalls.get());
            assertEquals(0, modernCalls.get());
        }

        @Test
        void modernRouteDoesNotTouchOldSystem() {
            assertEquals(new BigDecimal("11.00"), desk(Route.MODERN, answering("11.00", modernCalls)).quote(PARCEL));
            assertEquals(0, legacyCalls.get());
            assertEquals(1, modernCalls.get());
        }

        @Test
        void typeMissingInRouteTableStaysInOldSystem() {
            Shipment pallet = new Shipment("PALLET", 200000, 120, 80, 150, null);

            assertEquals(new BigDecimal("10.00"), desk(Route.MODERN, answering("11.00", modernCalls)).quote(pallet));
            assertEquals(0, modernCalls.get());
        }

        @Test
        void shadowAnswersFromOldSystemAndStaysQuietWhenBothAgree() {
            assertEquals(new BigDecimal("10.00"), desk(Route.SHADOW, answering("10.00", modernCalls)).quote(PARCEL));
            assertEquals(1, legacyCalls.get());
            assertEquals(1, modernCalls.get());
            assertEquals(List.of(), report.entries());
        }

        @Test
        void shadowReportsDifferenceButClientGetsOldAnswer() {
            assertEquals(new BigDecimal("10.00"), desk(Route.SHADOW, answering("11.00", modernCalls)).quote(PARCEL));
            assertEquals(List.of("PARCEL 2000 g: legacy 10.00, modern 11.00"), report.entries());
        }

        @Test
        void shadowTreatsDifferentScaleAsDifference() {
            desk(Route.SHADOW, answering("10.0", modernCalls)).quote(PARCEL);

            assertEquals(List.of("PARCEL 2000 g: legacy 10.00, modern 10.0"), report.entries());
        }

        @Test
        void shadowFailureIsIsolatedFromClient() {
            QuoteService broken = shipment -> {
                throw new IllegalStateException("brak taryfy");
            };

            assertEquals(new BigDecimal("10.00"), desk(Route.SHADOW, broken).quote(PARCEL));
            assertEquals(List.of("PARCEL 2000 g: modern failed: brak taryfy"), report.entries());
        }

        @Test
        void currentRoutesShowMigrationProgress() {
            assertEquals(Map.of("LETTER", Route.MODERN, "PARCEL", Route.SHADOW), new QuoteDesk().routes());
        }
    }

    @Nested
    class SolutionParallelRun {

        @Test
        void newParcelPricingAgreesWithOldSystemInShadow() {
            QuoteDesk desk = new QuoteDesk();
            int[] weights = {1, 5000, 5001, 6000, 6001, 12345, 29999, 30000};
            int[][] sizes = {{40, 30, 20}, {100, 50, 50}, {101, 10, 10}, {80, 61, 60}};
            String[] declared = {null, "500", "500.01", "1234.50", "9999.99"};

            for (int grams : weights) {
                for (int[] size : sizes) {
                    for (String value : declared) {
                        desk.quote(new Shipment("PARCEL", grams, size[0], size[1], size[2],
                                value == null ? null : new BigDecimal(value)));
                    }
                }
            }

            assertTrue(desk.report().entries().isEmpty(), () -> String.join("\n", desk.report().entries()));
        }
    }
}
