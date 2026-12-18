package pl.training.exercises.m5.ex05_stock_availability;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.exercises.m5.ex05_stock_availability.solution.StockAvailability;
import pl.training.exercises.m5.ex05_stock_availability.solution.StockReservationService;

@DisplayName("m5/ex05 solution kontrakt StockAvailability: fake")
final class FakeStockAvailabilityTest extends StockAvailabilityContractTest {
    @Override
    protected StockAvailability withFourKeyboards() {
        return new FakeStockAvailability(Map.of("KB-01", 4));
    }

    @Test
    @DisplayName("serwis rezerwacji działa na fake'u - bez magazynu, zegara i dziennika")
    void serviceRunsOnFake() {
        StockAvailability stock = new FakeStockAvailability(Map.of("KB-01", 2));
        ReservationResult result = new StockReservationService(stock).reserve("ZAM-1", List.of(new ReservationLine("KB-01", 2)));
        assertEquals(new ReservationResult(true, List.of()), result);
        assertEquals(0, stock.available("KB-01"));
    }

    /** Interfejs roli, nie nagłówkowy: tylko dwie operacje abstrakcyjne - te, których używa serwis. */
    @Test
    @DisplayName("rola ma tylko dwie operacje abstrakcyjne")
    void roleHasOnlyTheOperationsTheServiceUses() {
        List<String> abstractMethods = Arrays.stream(StockAvailability.class.getDeclaredMethods())
                .filter(method -> Modifier.isAbstract(method.getModifiers()))
                .map(Method::getName).sorted().toList();
        assertEquals(List.of("available", "reserve"), abstractMethods);
    }
}
