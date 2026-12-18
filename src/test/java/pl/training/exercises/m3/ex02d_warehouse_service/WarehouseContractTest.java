package pl.training.exercises.m3.ex02d_warehouse_service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.Sources;

/** Kontrakt ćwiczenia m3/ex02d. Wspólny dla start (Twój kod) i solution. */
abstract class WarehouseContractTest {

    protected abstract WarehouseDesk warehouse(Map<String, Integer> own, Map<String, Integer> partner);

    /** Hook: zakupy z dublerem magazynu, który zwraca podaną listę. W start dubler ma cztery metody. */
    protected abstract Purchasing plannerOver(List<String> lowStock);

    protected abstract String variantPackage();

    /** Hook: ile razy w wariancie pada {@code UnsupportedOperationException} (start: 3, cel: 0). */
    protected abstract int unsupportedOperations();

    private WarehouseDesk shop() {
        return warehouse(Map.of("KAWA-1", 5, "KUBEK-2", 40), Map.of("EKSPRES-9", 1, "MLYNEK-3", 12));
    }

    @Test
    @DisplayName("kasa rezerwuje towar we własnym magazynie")
    void reserve() {
        WarehouseDesk shop = shop();
        shop.reserve("KAWA-1", 3);
        assertEquals(2, shop.available("KAWA-1"));
    }

    @Test
    @DisplayName("brak towaru: komunikat i stan bez zmian")
    void insufficientStock() {
        WarehouseDesk shop = shop();
        var error = assertThrows(IllegalStateException.class, () -> shop.reserve("KAWA-1", 6));
        assertEquals("insufficient stock for KAWA-1: 5 < 6", error.getMessage());
        assertEquals(5, shop.available("KAWA-1"));
    }

    /** Pułapka: przyjęcie dostawy i kasa muszą pracować na tym samym obiekcie magazynu. */
    @Test
    @DisplayName("dostawa zwiększa stan widziany przez kasę i zakupy")
    void deliveryIsVisibleEverywhere() {
        WarehouseDesk shop = shop();
        shop.receiveDelivery("KAWA-1", 10);
        assertEquals(15, shop.available("KAWA-1"));
        assertEquals(List.of("EKSPRES-9 (1 szt.)"), shop.reorderList(10));
    }

    @Test
    @DisplayName("zakupy: najpierw własny magazyn, potem partner, każdy posortowany")
    void reorderListFromBothSources() {
        assertEquals(List.of("KAWA-1 (5 szt.)", "EKSPRES-9 (1 szt.)", "MLYNEK-3 (12 szt.)"), shop().reorderList(20));
    }

    @Test
    @DisplayName("zakupy z dublerem magazynu")
    void plannerWithStub() {
        assertEquals(List.of("FILTR-7 (0 szt.)"), plannerOver(List.of("FILTR-7 (0 szt.)")).reorderList(5));
    }

    @Test
    @DisplayName("miara: metody zakończone UnsupportedOperationException")
    void unsupportedOperationsMeasure() {
        long count = Sources.javaFiles(variantPackage()).stream().map(Sources::read)
                .mapToLong(text -> text.split("new UnsupportedOperationException", -1).length - 1).sum();
        assertEquals(unsupportedOperations(), count);
    }
}
