package pl.training.exercises.m9.ex00_coupling_map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.SourceDependencies;

/**
 * Wysyłka i powiadomienia: zachowanie, demonstracje sprzężeń i sprawdzenie Twojej mapy sprzężeń.
 * Testy mapy ({@link Documentation}) są pomijane, dopóki {@code CouplingMap.couplings()} jest puste.
 */
abstract class CouplingMapContractTest {
    private final Database db = new Database();

    /** Hook wariantu: {@code new <wariant>.ShopApp(db)}. */
    protected abstract Shop newShop(Database db);

    /** Hook wariantu: pakiet wariantu dla {@code SourceDependencies}. */
    protected abstract String variantPackage();

    /** Hook wariantu: {@code new <wariant>.CouplingMap()}. */
    protected abstract CouplingDocumentation documentation();

    private Shop shop() {
        Shop shop = newShop(db);
        shop.registerCustomer("C1", "anna@example.com", "600100200");
        shop.registerCustomer("C2", "jan@example.com", "");
        shop.registerCustomer("C3", "", "");
        return shop;
    }

    private String paidOrder(Shop shop, String customerId) {
        String id = shop.placeOrder(customerId, "ul. Polna 1, Poznań");
        shop.markPaid(id);
        return id;
    }

    /** Wszystkie scenariusze: zamówienie, płatność, wysyłka z SMS-em i z e-mailem. */
    private void fullDay() {
        Shop shop = shop();
        shop.ship(paidOrder(shop, "C1"));
        shop.ship(paidOrder(shop, "C2"));
    }

    @Nested
    @DisplayName("zachowanie sklepu")
    class Behaviour {
        @Test
        @DisplayName("wysyłka zapisuje przesyłkę, wysyła SMS i oznacza zamówienie jako wysłane")
        void shipmentCreatesShipmentSmsAndStatus() {
            Shop shop = shop();
            String id = paidOrder(shop, "C1");

            assertEquals("TRK-1", shop.ship(id));

            assertEquals(id, db.select("shipments", "TRK-1").get("order_id"));
            assertEquals(Map.of("recipient", "sms:600100200", "text", "Paczka O-1 w drodze, numer TRK-1"),
                    db.select("notifications", "N-1"));
            assertEquals("S", db.select("orders", id).get("status"));
        }

        @Test
        @DisplayName("klient bez telefonu dostaje e-mail")
        void customerWithoutPhoneGetsEmail() {
            Shop shop = shop();
            shop.ship(paidOrder(shop, "C2"));
            assertEquals("jan@example.com", db.select("notifications", "N-1").get("recipient"));
        }

        @Test
        @DisplayName("nieopłaconego zamówienia nie można wysłać")
        void unpaidOrderCannotBeShipped() {
            Shop shop = shop();
            String id = shop.placeOrder("C1", "ul. Polna 1, Poznań");
            var error = assertThrows(IllegalStateException.class, () -> shop.ship(id));
            assertEquals("order O-1 is not paid", error.getMessage());
        }
    }

    @Nested
    @DisplayName("sprzężenia niewidoczne w importach (demonstracje)")
    class Demonstrations {
        @Test
        @DisplayName("graf importów pokazuje tylko shipping -> notifications i żadnego cyklu")
        void importGraphShowsOnlyOneDependency() {
            var dependencies = SourceDependencies.ofPackage(variantPackage());
            assertEquals(Set.of("shipping -> notifications"), dependencies.dependencies());
            assertEquals(Set.of(), dependencies.cycles());
        }

        /** Sprzężenie czasowe: przesyłka jest zapisana, powiadomienie się nie udało, zamówienie dalej „opłacone”. */
        @Test
        @DisplayName("błąd powiadomienia przerywa nadanie po zapisaniu przesyłki")
        void notificationFailureLeavesShipmentWithoutStatus() {
            Shop shop = shop();
            String id = paidOrder(shop, "C3");

            var error = assertThrows(IllegalStateException.class, () -> shop.ship(id));

            assertEquals("customer C3 has no contact", error.getMessage());
            assertNotNull(db.select("shipments", "TRK-1"));
            assertEquals("P", db.select("orders", id).get("status"));
        }
    }

    @Nested
    @DisplayName("Twoja mapa sprzężeń")
    class Documentation {
        private void assumeStarted() {
            assumeFalse(documentation().couplings().isEmpty(),
                    "CouplingMap jest pusta - uzupełnij ją według README, wtedy te testy się włączą");
        }

        @Test
        @DisplayName("sprzężenia przez kod są dokładnie tym, co pokazuje graf importów")
        void codeCouplingsMatchImportGraph() {
            assumeStarted();
            assertEquals(SourceDependencies.ofPackage(variantPackage()).dependencies(), pairs(Coupling.Kind.CODE));
        }

        @Test
        @DisplayName("macierz dostępu do tabel zgadza się z dziennikiem bazy")
        void tableAccessMatchesObservedAccess() {
            assumeStarted();
            fullDay();
            assertEquals(new TreeSet<>(documentation().tableAccess()), db.accessLog());
        }

        @Test
        @DisplayName("każda tabela ma właściciela, który do niej zapisuje")
        void everyTableHasOwnerWhoWritesIt() {
            assumeStarted();
            Map<String, String> owners = documentation().tableOwners();
            assertEquals(Set.of("customers", "notifications", "orders", "shipments"), owners.keySet());
            owners.forEach((table, owner) -> assertTrue(
                    documentation().tableAccess().contains(owner + " writes " + table), table + " -> " + owner));
        }

        @Test
        @DisplayName("każdy dostęp do cudzej tabeli jest wpisany jako sprzężenie przez bazę")
        void foreignTableAccessIsDatabaseCoupling() {
            assumeStarted();
            Map<String, String> owners = documentation().tableOwners();
            var derived = new TreeSet<String>();
            for (String access : documentation().tableAccess()) {
                String[] parts = access.split(" ");
                if (!parts[0].equals(owners.get(parts[2]))) {
                    derived.add(parts[0] + " -> " + owners.get(parts[2]));
                }
            }
            assertEquals(derived, pairs(Coupling.Kind.DATABASE));
        }

        @Test
        @DisplayName("sprzężenie czasowe wysyłki z powiadomieniami jest wpisane")
        void temporalCouplingIsDocumented() {
            assumeStarted();
            assertEquals(Set.of("shipping -> notifications"), pairs(Coupling.Kind.TEMPORAL));
        }

        /** Pułapka: cykl, którego graf importów nie pokazuje, bo jedna jego strona to odczyt cudzej tabeli. */
        @Test
        @DisplayName("mapa ujawnia cykl shipping <-> notifications niewidoczny w importach")
        void hiddenCycleIsDocumented() {
            assumeStarted();
            List<String> all = documentation().couplings().stream().map(Coupling::pair).toList();
            assertTrue(all.contains("shipping -> notifications") && all.contains("notifications -> shipping"), all.toString());
        }

        private Set<String> pairs(Coupling.Kind kind) {
            return documentation().couplings().stream()
                    .filter(coupling -> coupling.kind() == kind)
                    .map(Coupling::pair)
                    .collect(Collectors.toCollection(TreeSet::new));
        }
    }
}
