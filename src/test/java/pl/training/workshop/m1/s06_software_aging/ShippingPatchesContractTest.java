package pl.training.workshop.m1.s06_software_aging;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Testy charakteryzujące każdej łatki z osi czasu w README (krok 1). Utrwalają też skutki uboczne łatek:
 * rozjazd szacunku z kasą w aplikacji mobilnej - to wynik „chirurgii bez znajomości projektu” (Parnas).
 */
abstract class ShippingPatchesContractTest {
    private static final LocalDate JUNE = LocalDate.of(2025, 6, 10);
    private static final String WARSAW = "00-950";
    private static final String SWINOUJSCIE = "72-600";

    protected abstract ShippingCosts calculator();

    private String cost(String customer, String goods, String zip, LocalDate date, boolean mobile) {
        return calculator().cost(customer, new BigDecimal(goods), zip, date, mobile).toPlainString();
    }

    private String estimate(String goods, LocalDate date) {
        return calculator().estimate(new BigDecimal(goods), date).toPlainString();
    }

    private static LocalDate december(int day) {
        return LocalDate.of(2025, 12, day);
    }

    @Nested
    @DisplayName("reguła pierwotna (2018)")
    class Original {
        @Test
        @DisplayName("14.99 poniżej 200 zł, 0.00 od 200.00 włącznie")
        void baseRuleWithInclusiveThreshold() {
            assertEquals("14.99", cost("K1", "199.99", WARSAW, JUNE, false));
            assertEquals("0.00", cost("K1", "200.00", WARSAW, JUNE, false));
        }
    }

    @Nested
    @DisplayName("łatka 1: ryczałt B2B (2019)")
    class B2b {
        @Test
        @DisplayName("klient B2B płaci 9.99 niezależnie od kwoty")
        void b2bPaysFlatRate() {
            assertEquals("9.99", cost("B2B-HURT-7", "1000.00", WARSAW, JUNE, false));
        }

        /** Łapie przeniesienie reguły B2B za dopłaty (np. jako „korekta” na końcu metody). */
        @Test
        @DisplayName("ryczałt B2B omija dopłatę świąteczną i promową")
        void b2bIgnoresHolidayAndFerry() {
            assertEquals("9.99", cost("B2B-HURT-7", "50.00", SWINOUJSCIE, december(10), false));
        }

        /** Łapie „ulepszenie” przy przenoszeniu: equalsIgnoreCase albo toUpperCase. */
        @Test
        @DisplayName("prefiks rozróżnia wielkość liter: b2b-7 płaci według cennika ogólnego")
        void b2bPrefixIsCaseSensitive() {
            assertEquals("14.99", cost("b2b-7", "50.00", WARSAW, JUNE, false));
        }
    }

    @Nested
    @DisplayName("łatki 2 i 3: dopłata świąteczna w kasie i jej kopia w szacunku (2020)")
    class Holiday {
        /** Łapie scalenie kopii z {@code isBefore(24 grudnia)} albo {@code < 24}. */
        @Test
        @DisplayName("dopłata od 1 do 24 grudnia włącznie, 25 grudnia już nie")
        void holidaySurchargeFromDecember1To24() {
            assertEquals("19.99", cost("K1", "50.00", WARSAW, december(1), false));
            assertEquals("19.99", cost("K1", "50.00", WARSAW, december(24), false));
            assertEquals("14.99", cost("K1", "50.00", WARSAW, december(25), false));
            assertEquals("14.99", cost("K1", "50.00", WARSAW, LocalDate.of(2025, 11, 30), false));
        }

        @Test
        @DisplayName("dopłata także przy darmowej dostawie: 0.00 + 5.00")
        void holidaySurchargeEvenWhenShippingIsFree() {
            assertEquals("5.00", cost("K1", "250.00", WARSAW, december(10), false));
        }

        @Test
        @DisplayName("szacunek w koszyku zgadza się z kasą dla zwykłego klienta, także na granicach")
        void estimateMatchesCostForOrdinaryCustomer() {
            for (LocalDate date : new LocalDate[] {december(1), december(24), december(25), JUNE}) {
                for (String goods : new String[] {"199.99", "200.00"}) {
                    assertEquals(cost("K1", goods, WARSAW, date, false), estimate(goods, date), goods + " " + date);
                }
            }
        }
    }

    @Nested
    @DisplayName("łatka 4: próg 150 zł w aplikacji, parametr-flaga (2021)")
    class MobileApp {
        @Test
        @DisplayName("w aplikacji darmowa dostawa od 150.00, w przeglądarce dalej od 200")
        void mobileAppThresholdIs150() {
            assertEquals("0.00", cost("K1", "150.00", WARSAW, JUNE, true));
            assertEquals("14.99", cost("K1", "149.99", WARSAW, JUNE, true));
            assertEquals("14.99", cost("K1", "150.00", WARSAW, JUNE, false));
        }

        /**
         * Skutek łatek: szacunek (łatka 3) nie zna progu z łatki 4. Klient aplikacji widzi w koszyku 14.99,
         * a w kasie płaci 0.00. Utrwalone, nie naprawione - naprawa to zmiana zachowania szacunku.
         */
        @Test
        @DisplayName("ROZJAZD: szacunek w koszyku nie zna progu aplikacji (14.99 zamiast 0.00) - utrwalony")
        void estimateIgnoresMobileThreshold() {
            assertEquals("0.00", cost("K1", "170.00", WARSAW, JUNE, true));
            assertEquals("14.99", estimate("170.00", JUNE));
        }
    }

    @Nested
    @DisplayName("łatka 5: prom do Świnoujścia (2022)")
    class Ferry {
        @Test
        @DisplayName("kody 72-6xx: +20.00 do każdego kosztu, także darmowej dostawy i z dopłatą świąteczną")
        void ferrySurchargeForSwinoujscie() {
            assertEquals("34.99", cost("K1", "50.00", SWINOUJSCIE, JUNE, false));
            assertEquals("20.00", cost("K1", "250.00", SWINOUJSCIE, JUNE, false));
            assertEquals("39.99", cost("K1", "50.00", SWINOUJSCIE, december(20), false));
        }
    }
}
