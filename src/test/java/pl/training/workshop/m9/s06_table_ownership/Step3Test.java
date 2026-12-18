package pl.training.workshop.m9.s06_table_ownership;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.workshop.m9.s06_table_ownership.step3.AccessDenied;
import pl.training.workshop.m9.s06_table_ownership.step3.Database;

@DisplayName("m9/s06 step3")
final class Step3Test extends TableOwnershipContractTest {
    @Override
    protected ShopOperations newShop() {
        return new pl.training.workshop.m9.s06_table_ownership.step3.ShopApp();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m9.s06_table_ownership.step3";
    }

    // Testy tylko dla kroku 3: granicę wymusza „baza”, a nie przegląd kodu.

    @Test
    @DisplayName("lojalność sięgająca do tabeli orders dostaje AccessDenied przy pierwszym zapytaniu")
    void loyaltyCannotTouchOrders() {
        var error = assertThrows(AccessDenied.class, () -> new Database().schemaFor("loyalty").table("orders"));
        assertEquals("loyalty has no access to table orders", error.getMessage());
    }

    @Test
    @DisplayName("raport nie ma dostępu do żadnej tabeli - czyta tylko modele opublikowane")
    void reportsHaveNoTables() {
        assertThrows(AccessDenied.class, () -> new Database().schemaFor("reports").table("orders"));
        assertThrows(AccessDenied.class, () -> new Database().schemaFor("reports").table("loyalty_points"));
    }

    @Test
    @DisplayName("właściciel ma dostęp do swojej tabeli")
    void ownerCanUseItsTable() {
        assertTrue(new Database().schemaFor("orders").table("orders").isEmpty());
    }
}
