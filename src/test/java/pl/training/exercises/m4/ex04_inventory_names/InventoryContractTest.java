package pl.training.exercises.m4.ex04_inventory_names;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Stany magazynowe i kompletacja, wspólne dla start (Twój kod) i solution. */
abstract class InventoryContractTest {

    protected abstract InventoryApi newInventory();

    protected abstract Picking newPicking(InventoryApi inventory);

    @Test
    @DisplayName("stara nazwa chk działa: przyjęte 5 sztuk, sprawdzenie 5 i 6")
    void chkStillWorks() {
        InventoryApi inventory = newInventory();
        inventory.receive("KAWA-1KG", 5);
        assertTrue(inventory.chk("KAWA-1KG", 5));
        assertFalse(inventory.chk("KAWA-1KG", 6));
        assertFalse(inventory.chk("HERBATA", 1));
    }

    @Test
    @DisplayName("kompletacja wydaje towar i podaje, ile zostało")
    void pickingReleasesStock() {
        InventoryApi inventory = newInventory();
        inventory.receive("KAWA-1KG", 5);
        Picking picking = newPicking(inventory);
        assertEquals("ZAM-7: wydano 3 x KAWA-1KG, zostało 2", picking.pick("ZAM-7", "KAWA-1KG", 3));
        assertEquals("ZAM-8: brak KAWA-1KG", picking.pick("ZAM-8", "KAWA-1KG", 3));
    }

    /**
     * Łapie zmianę nazwy pola {@code qty} bez zachowania nazwy kolumny: eksport czyta pola przez refleksję,
     * więc nagłówek zmieniłby się na {@code quantity;sku}, a hurtownia nie znalazłaby kolumny {@code qty}.
     */
    @Test
    @DisplayName("CSV dla hurtowni: nagłówek qty;sku bez zmian")
    void csvHeaderIsStable() {
        InventoryApi inventory = newInventory();
        inventory.receive("KAWA-1KG", 5);
        inventory.receive("CUKIER", 12);
        assertEquals("qty;sku\n12;CUKIER\n5;KAWA-1KG", inventory.exportCsv());
    }
}
