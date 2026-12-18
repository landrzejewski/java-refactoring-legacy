package pl.training.exercises.m5.ex01_shipment_pull_up;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Trzy rodzaje przesyłek. Wspólne dla start (Twój kod) i solution. Przesyłki są wołane jako {@link ShipmentView},
 * czyli przez typ bazowy.
 */
abstract class ShipmentContractTest {
    protected abstract ShipmentView courier(String trackingNumber, BigDecimal weightKg, String code);

    protected abstract ShipmentView locker(String trackingNumber, BigDecimal weightKg, String code);

    protected abstract ShipmentView pickup(String trackingNumber, BigDecimal weightKg, String code);

    private ShipmentView courier() {
        return courier("PL100200", new BigDecimal("2.40"), "LP-55120");
    }

    private ShipmentView locker() {
        return locker("PL100201", new BigDecimal("1.10"), "KRA01M");
    }

    private ShipmentView pickup() {
        return pickup("PL100202", new BigDecimal("7.00"), "4821");
    }

    /**
     * Łapie naiwny Pull Up Field: pole {@code weightKg} dodane w {@code Shipment}, ale deklaracja w podklasie
     * została i to ją ustawia konstruktor. {@code weightKg()} z klasy bazowej zwraca wtedy {@code null}.
     */
    @Test
    @DisplayName("waga przez typ bazowy dla każdego rodzaju przesyłki")
    void weightForEverySubtype() {
        assertEquals(new BigDecimal("2.40"), courier().weightKg());
        assertEquals(new BigDecimal("1.10"), locker().weightKg());
        assertEquals(new BigDecimal("7.00"), pickup().weightKg());
    }

    @Test
    @DisplayName("numer śledzenia przez typ bazowy dla każdego rodzaju przesyłki")
    void trackingNumberForEverySubtype() {
        assertEquals("PL100200", courier().trackingNumber());
        assertEquals("PL100201", locker().trackingNumber());
        assertEquals("PL100202", pickup().trackingNumber());
    }

    @Test
    @DisplayName("adres śledzenia kuriera i paczkomatu ma tę samą postać (format i konkatenacja dają to samo)")
    void courierAndLockerTrackingUrl() {
        assertEquals("https://track.shop.pl/PL100200", courier().trackingUrl());
        assertEquals("https://track.shop.pl/PL100201", locker().trackingUrl());
    }

    /**
     * Łapie przeniesienie {@code trackingUrl()} w górę bez sprawdzenia, czy jest poprawne dla KAŻDEJ podklasy,
     * i usunięcie wersji z {@code PickupShipment} („to też kopia”). Odbiór osobisty ma inny adres.
     */
    @Test
    @DisplayName("adres śledzenia odbioru osobistego ma parametr ?pickup")
    void pickupTrackingUrlDiffers() {
        assertEquals("https://track.shop.pl/PL100202?pickup", pickup().trackingUrl());
    }

    /** Pole {@code code} ma w każdym rodzaju inne znaczenie - po zmianach etykiety mają być takie same. */
    @Test
    @DisplayName("etykiety: list przewozowy, kod paczkomatu, PIN")
    void labelsUseCodeInItsOwnMeaning() {
        assertEquals("Kurier, list przewozowy LP-55120", courier().label());
        assertEquals("Paczkomat KRA01M", locker().label());
        assertEquals("Odbiór osobisty, PIN 4821", pickup().label());
    }
}
