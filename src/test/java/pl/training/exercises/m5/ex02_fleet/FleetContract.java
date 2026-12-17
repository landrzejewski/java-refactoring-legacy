package pl.training.exercises.m5.ex02_fleet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Zachowanie floty. Te same testy uruchamia {@link FleetTest} na kodzie startowym i na rozwiązaniu.
 * Testy korzystają tylko z kontraktu {@link FleetService}.
 */
abstract class FleetContract {

    private FleetService fleet;

    protected abstract FleetService fleet();

    @BeforeEach
    void setUp() {
        fleet = fleet();
        fleet.registerCar("WX 1234A", "Skoda Octavia");
        fleet.registerVan("WX 55V", "Ford Transit");
        fleet.registerElectricCar("KR 5E", "Tesla Model 3", 400);
        fleet.registerTruck("WGM 77", "Volvo FH", 18000);
    }

    @Test
    void describesEachKindOfVehicle() {
        assertEquals("WX 1234A Skoda Octavia, miejsca: 5, przeglad co 15000 km", fleet.describe("WX 1234A"));
        assertEquals("WX 55V Ford Transit, miejsca: 3, przeglad co 15000 km", fleet.describe("WX 55V"));
        assertEquals("KR 5E Tesla Model 3, miejsca: 5, EV zasieg 400 km, przeglad co 30000 km", fleet.describe("KR 5E"));
        assertEquals("WGM 77 Volvo FH, miejsca: 2, ladownosc 18000 kg, przeglad co 10000 km", fleet.describe("WGM 77"));
    }

    @Test
    void truckDescriptionShowsAttachedTrailer() {
        fleet.attachTrailer("WGM 77");

        assertEquals("WGM 77 Volvo FH, miejsca: 2, ladownosc 18000 kg + naczepa 12000 kg, przeglad co 10000 km",
                fleet.describe("WGM 77"));
    }

    @ParameterizedTest(name = "{0}, {1} km -> {2}")
    @CsvSource({
            "WX 1234A, 100, 45.00",
            "WX 1234A, 333, 149.85",
            "WX 55V,   100, 45.00",
            "WGM 77,   100, 95.00",
            "WGM 77,     1, 0.95"})
    void tripCostIsRatePerKilometre(String plate, int distanceKm, String expectedCost) {
        assertEquals(new BigDecimal(expectedCost), fleet.tripCost(plate, distanceKm));
    }

    @Test
    void trailerRaisesTruckRate() {
        fleet.attachTrailer("WGM 77");

        assertEquals(new BigDecimal("125.00"), fleet.tripCost("WGM 77", 100));
    }

    @ParameterizedTest(name = "zasięg 400, {0} km -> {1}")
    @CsvSource({
            "100, 12.00",
            "400, 48.00",
            "401, 68.12",
            "800, 116.00",
            "801, 136.12"})
    void electricCarPaysForEachChargingStopBeyondRange(int distanceKm, String expectedCost) {
        assertEquals(new BigDecimal(expectedCost), fleet.tripCost("KR 5E", distanceKm));
    }

    @Test
    void trailerAddsTwelveTonnesOfCapacity() {
        assertEquals(18000, fleet.loadCapacityKg("WGM 77"));

        fleet.attachTrailer("WGM 77");

        assertEquals(30000, fleet.loadCapacityKg("WGM 77"));
    }

    @Test
    void secondTrailerIsRejected() {
        fleet.attachTrailer("WGM 77");

        assertThrows(IllegalStateException.class, () -> fleet.attachTrailer("WGM 77"));
        assertEquals(30000, fleet.loadCapacityKg("WGM 77"));
    }

    @Test
    void trailerBelongsToOneTruckOnly() {
        fleet.registerTruck("WGM 78", "MAN TGX", 15000);

        fleet.attachTrailer("WGM 77");

        assertEquals(15000, fleet.loadCapacityKg("WGM 78"));
        assertEquals(new BigDecimal("95.00"), fleet.tripCost("WGM 78", 100));
    }

    @ParameterizedTest(name = "{0} nie jest ciężarówką")
    @ValueSource(strings = {"WX 1234A", "WX 55V", "KR 5E"})
    void truckOperationsAreRejectedForOtherVehicles(String plate) {
        assertThrows(IllegalArgumentException.class, () -> fleet.attachTrailer(plate));
        assertThrows(IllegalArgumentException.class, () -> fleet.loadCapacityKg(plate));
    }

    @ParameterizedTest(name = "dystans {0} jest odrzucany")
    @ValueSource(ints = {0, -5})
    void nonPositiveDistanceIsRejected(int distanceKm) {
        assertThrows(IllegalArgumentException.class, () -> fleet.tripCost("KR 5E", distanceKm));
    }

    @Test
    void invalidRegistrationsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> fleet.registerCar("WX 1234A", "Toyota Corolla"));
        assertThrows(IllegalArgumentException.class, () -> fleet.registerElectricCar("KR 6E", "Nissan Leaf", 0));
        assertThrows(IllegalArgumentException.class, () -> fleet.registerTruck("WGM 79", "Scania R", 0));
        assertEquals("WX 1234A Skoda Octavia, miejsca: 5, przeglad co 15000 km", fleet.describe("WX 1234A"));
    }

    @Test
    void unknownPlateIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> fleet.describe("XX 000"));
        assertThrows(IllegalArgumentException.class, () -> fleet.tripCost("XX 000", 10));
        assertThrows(IllegalArgumentException.class, () -> fleet.attachTrailer("XX 000"));
    }
}
