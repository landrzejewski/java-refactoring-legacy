package pl.training.exercises.m4.ex02_parcel_cost;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Wycena paczki, wspólna dla start (Twój kod) i solution. */
abstract class ParcelPricingContractTest {
    private static final ZoneId ZONE = ZoneOffset.UTC;
    private static final Clock MORNING = Clock.fixed(Instant.parse("2026-03-10T09:30:00Z"), ZONE);
    private static final DeliveryAddress CITY = new DeliveryAddress("Poznań", false);
    private static final DeliveryAddress VILLAGE = new DeliveryAddress("Wetlina", true);

    protected abstract ParcelPricing newCalculator(Clock clock);

    /**
     * Czy wariant czyta zegar raz na wycenę. Start czyta go dwa razy (godzina, potem data) - to świadoma
     * decyzja do podjęcia osobno, więc rozwiązanie nadpisuje hook.
     */
    protected boolean readsClockOnce() {
        return false;
    }

    @Test
    @DisplayName("waga rzeczywista większa od gabarytowej: 2.00 kg x 1.80 + 9.99")
    void realWeightWins() {
        Parcel parcel = new Parcel(new BigDecimal("2.00"), 30, 20, 10, CITY);
        assertEquals(new BigDecimal("13.59"), newCalculator(MORNING).quote(parcel).cost());
    }

    @Test
    @DisplayName("waga gabarytowa większa od rzeczywistej: 60x40x40 / 5000 = 19.20 kg")
    void volumetricWeightWins() {
        Parcel parcel = new Parcel(new BigDecimal("1.00"), 60, 40, 40, CITY);
        assertEquals(new BigDecimal("44.55"), newCalculator(MORNING).quote(parcel).cost());
    }

    @Test
    @DisplayName("miejscowość oddalona: dopłata 15.00")
    void remoteAreaSurcharge() {
        Parcel parcel = new Parcel(new BigDecimal("2.00"), 30, 20, 10, VILLAGE);
        assertEquals(new BigDecimal("28.59"), newCalculator(MORNING).quote(parcel).cost());
    }

    /** Łapie {@code boolean remote = parcel.address().isRemote()} wyodrębnione przed sprawdzeniem null. */
    @Test
    @DisplayName("automat paczkowy (adres null): wycena bez NPE i bez dopłaty")
    void parcelLockerHasNoAddress() {
        Parcel parcel = new Parcel(new BigDecimal("2.00"), 30, 20, 10, null);
        ParcelQuote quote = assertDoesNotThrow(() -> newCalculator(MORNING).quote(parcel));
        assertEquals(new BigDecimal("13.59"), quote.cost());
    }

    @Test
    @DisplayName("przed 15:00 kurier odbiera tego samego dnia, od 15:00 następnego")
    void pickupCutoff() {
        Parcel parcel = new Parcel(new BigDecimal("2.00"), 30, 20, 10, CITY);
        Clock beforeCutoff = Clock.fixed(Instant.parse("2026-03-10T14:59:00Z"), ZONE);
        Clock atCutoff = Clock.fixed(Instant.parse("2026-03-10T15:00:00Z"), ZONE);
        assertEquals(LocalDate.of(2026, 3, 10), newCalculator(beforeCutoff).quote(parcel).pickupDate());
        assertEquals(LocalDate.of(2026, 3, 11), newCalculator(atCutoff).quote(parcel).pickupDate());
    }

    /**
     * Dwa odczyty zegara to dwie chwile (slajd 4.2). Gdy godzina jest czytana tuż przed północą, a data tuż
     * po niej, start wylicza odbiór na pojutrze. Jedna zmienna {@code now} daje jutro. Wynik zależy od
     * decyzji zapisanej w hooku {@link #readsClockOnce()}.
     */
    @Test
    @DisplayName("odczyt zegara na przełomie doby: dwa odczyty dają pojutrze, jeden - jutro")
    void midnightBetweenTwoClockReads() {
        TickingClock clock = new TickingClock(ZONE, List.of(
                Instant.parse("2026-03-10T23:59:59.999Z"),
                Instant.parse("2026-03-11T00:00:00Z")));
        Parcel parcel = new Parcel(new BigDecimal("2.00"), 30, 20, 10, CITY);
        LocalDate expected = readsClockOnce() ? LocalDate.of(2026, 3, 11) : LocalDate.of(2026, 3, 12);
        assertEquals(expected, newCalculator(clock).quote(parcel).pickupDate());
    }
}
