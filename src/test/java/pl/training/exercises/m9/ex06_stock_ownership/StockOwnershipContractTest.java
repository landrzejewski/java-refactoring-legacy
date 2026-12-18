package pl.training.exercises.m9.ex06_stock_ownership;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.Ratchet;
import pl.training.support.SourceDependencies;
import pl.training.support.Sources;

/** Kontrakt ćwiczenia m9/ex06: stany magazynowe zachowują się tak samo, a tabela {@code stock} zyskuje właściciela. */
abstract class StockOwnershipContractTest {
    private StoreOperations store;

    /** Hook wariantu: {@code new StoreApp()} z pakietu start albo solution. */
    protected abstract StoreOperations newStore();

    /** Hook wariantu: pakiet wariantu. */
    protected abstract String variantPackage();

    /** Stan bazowy: moduły inne niż {@code inventory}, które znają tabelę {@code stock} (nazwę albo kolumny). Docelowo żaden. */
    protected Set<String> modulesKnowingStockTable() {
        return Set.of();
    }

    @BeforeEach
    void products() {
        store = newStore();
        store.addProduct("MUG-1", "Kubek", 5);
        store.addProduct("TEA-1", "Herbata", 2);
    }

    private static LinkedHashMap<String, Integer> lines(Object... skuAndQuantity) {
        var lines = new LinkedHashMap<String, Integer>();
        for (int i = 0; i < skuAndQuantity.length; i += 2) {
            lines.put((String) skuAndQuantity[i], (Integer) skuAndQuantity[i + 1]);
        }
        return lines;
    }

    @Nested
    @DisplayName("zamówienia")
    class Orders {
        @Test
        @DisplayName("zamówienie zmniejsza stan każdej pozycji")
        void orderReducesStock() {
            assertEquals("O-1", store.placeOrder(lines("MUG-1", 2, "TEA-1", 1)));
            assertEquals(3, store.onHand("MUG-1"));
            assertEquals(1, store.onHand("TEA-1"));
        }

        @Test
        @DisplayName("można zamówić dokładnie tyle, ile jest na stanie")
        void orderWholeStock() {
            store.placeOrder(lines("TEA-1", 2));
            assertEquals(0, store.onHand("TEA-1"));
        }

        /**
         * Pułapka: wywołanie {@code inventory.reserve(sku, qty)} w pętli po pozycjach pobierze kubki,
         * zanim okaże się, że herbaty brakuje. Rezerwacja całego zamówienia musi być „wszystko albo nic”.
         */
        @Test
        @DisplayName("brak towaru w drugiej pozycji: błąd i stan pierwszej pozycji bez zmian")
        void missingSecondLineChangesNothing() {
            var error = assertThrows(IllegalStateException.class,
                    () -> store.placeOrder(lines("MUG-1", 2, "TEA-1", 3)));
            assertEquals("out of stock TEA-1", error.getMessage());
            assertEquals(5, store.onHand("MUG-1"));
            assertEquals(2, store.onHand("TEA-1"));
        }

        @Test
        @DisplayName("nieznany produkt: IllegalArgumentException")
        void unknownProduct() {
            var error = assertThrows(IllegalArgumentException.class, () -> store.placeOrder(lines("NOPE", 1)));
            assertEquals("unknown product NOPE", error.getMessage());
        }
    }

    @Nested
    @DisplayName("zwroty")
    class Returns {
        @Test
        @DisplayName("zwrot towaru sprawnego wraca na stan")
        void returnRestocks() {
            store.acceptReturn("TEA-1", 2, false);
            assertEquals(4, store.onHand("TEA-1"));
        }

        @Test
        @DisplayName("towar uszkodzony nie wraca na stan")
        void damagedReturnIsNotRestocked() {
            store.acceptReturn("TEA-1", 2, true);
            assertEquals(2, store.onHand("TEA-1"));
        }

        @Test
        @DisplayName("zwrot nieznanego produktu: IllegalArgumentException, także dla uszkodzonego")
        void unknownProductReturn() {
            assertThrows(IllegalArgumentException.class, () -> store.acceptReturn("NOPE", 1, true));
        }
    }

    @Nested
    @DisplayName("raport i własność tabeli")
    class Ownership {
        @Test
        @DisplayName("raport pokazuje wszystkie stany i listę poniżej 3 sztuk")
        void stockReport() {
            store.placeOrder(lines("MUG-1", 3));
            assertEquals("""
                    STAN MAGAZYNU
                    MUG-1;Kubek;2
                    TEA-1;Herbata;2
                    niski stan: MUG-1, TEA-1
                    """, store.stockReport());
        }

        @Test
        @DisplayName("tabelę stock zna tylko jej właściciel (zapadka)")
        void onlyInventoryKnowsStockTable() {
            Ratchet.check(modulesKnowing("\"stock\""), modulesKnowingStockTable());
        }

        /**
         * Pułapka: „interfejs” {@code Inventory.findRow(sku)} zwracający wiersz tabeli przechodzi zapadkę nazwy
         * tabeli, ale klienci dalej czytają kolumnę {@code on_hand} - interfejs nic nie ukrywa (slajd 9.3).
         */
        @Test
        @DisplayName("kolumn tabeli stock nie zna żaden moduł poza właścicielem (zapadka)")
        void onlyInventoryKnowsStockColumns() {
            Ratchet.check(modulesKnowing("\"on_hand\""), modulesKnowingStockTable());
        }

        @Test
        @DisplayName("moduły używają z magazynu tylko Inventory i StockLevel")
        void modulesUseOnlyInventoryInterface() {
            var allowed = Map.of(
                    "orders", Set.of("inventory.Inventory"),
                    "returns", Set.of("inventory.Inventory"),
                    "reports", Set.of("inventory.Inventory", "inventory.StockLevel"));
            assertEquals(Set.of(), SourceDependencies.ofPackage(variantPackage()).typeViolations(allowed));
        }
    }

    private Set<String> modulesKnowing(String literal) {
        var result = new TreeSet<String>();
        for (String module : Set.of("orders", "returns", "reports")) {
            for (Path file : Sources.javaFiles(variantPackage() + "." + module)) {
                if (Sources.read(file).contains(literal)) {
                    result.add(module);
                }
            }
        }
        return result;
    }
}
