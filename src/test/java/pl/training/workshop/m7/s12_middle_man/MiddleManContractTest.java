package pl.training.workshop.m7.s12_middle_man;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.Sources;

/**
 * Ukrycie delegata i usunięcie pośrednika (slajd 7.12). Zachowanie sklepu jest takie samo we wszystkich wariantach,
 * łącznie z dodatkowymi zadaniami pośrednika: „Gość” dla brakującego klienta i pamięcią podręczną adresów e-mail.
 * Hooki dotyczą tylko struktury kodu, którą sprawdzamy, czytając źródła wariantu.
 */
abstract class MiddleManContractTest {
    private static final Customer ANNA = new Customer(7, new Address("ul. Długa 5", "00-950", "Warszawa"));
    private static final Customer GUEST = new Customer(999, new Address("ul. Krótka 1", "30-001", "Kraków"));

    /** Repozytorium CRM w pamięci, liczy zapytania. */
    private final Map<String, Integer> queries = new HashMap<>();
    private final CustomerRepository crm = new CustomerRepository() {
        @Override
        public String name(long id) {
            count("name");
            if (id != 7) {
                throw new NoSuchElementException("no customer " + id);
            }
            return "Anna Nowak";
        }

        @Override
        public String email(long id) {
            count("email");
            return "anna@example.com";
        }

        @Override
        public int orders(long id) {
            count("orders");
            return id == 7 ? 12 : 3;
        }

        private void count(String query) {
            queries.merge(query, 1, Integer::sum);
        }
    };

    private ShopFront shop;

    /** Hook wariantu: sklep złożony przez klasę {@code Shop} danego kroku. */
    protected abstract ShopFront newShop(CustomerRepository repository);

    /** Hook wariantu: pakiet z kodem kroku, np. {@code pl.training.workshop.m7.s12_middle_man.start}. */
    protected abstract String variantPackage();

    /** Start: drukarka etykiet przechodzi przez {@code order.customer().address()}. Od kroku 1: nie. */
    protected boolean printerKnowsAddressStructure() {
        return false;
    }

    /** Krok 4: pośrednik {@code CustomerDirectory} usunięty. */
    protected boolean directoryRemoved() {
        return false;
    }

    @BeforeEach
    void shop() {
        shop = newShop(crm);
    }

    @Nested
    @DisplayName("zachowanie sklepu")
    class Behaviour {
        @Test
        @DisplayName("etykieta: numer zamówienia, odbiorca z CRM, adres dostawy")
        void labelContent() {
            assertEquals("ZAM-7\nOdbiorca: Anna Nowak\nul. Długa 5\n00-950 Warszawa\n", shop.shippingLabel("ZAM-7", ANNA));
        }

        /** Łapie usunięcie pośrednika bez przeniesienia tłumaczenia wyjątku na wartość domyślną. */
        @Test
        @DisplayName("zamówienie gościa (brak konta w CRM) dalej ma odbiorcę „Gość”")
        void missingCustomerPrintsGuest() {
            assertEquals("ZAM-8\nOdbiorca: Gość\nul. Krótka 1\n30-001 Kraków\n", shop.shippingLabel("ZAM-8", GUEST));
        }

        /** Łapie usunięcie pośrednika razem z pamięcią podręczną: trzy potwierdzenia = trzy zapytania do CRM. */
        @Test
        @DisplayName("powtarzane potwierdzenia pytają CRM o e-mail tylko raz")
        void emailIsCached() {
            for (int i = 0; i < 3; i++) {
                assertEquals("anna@example.com", shop.confirmationRecipient(7));
            }
            assertEquals(1, queries.get("email"));
        }

        @Test
        @DisplayName("oznaczenie stałego klienta od 10 zamówień, bez pamięci podręcznej")
        void loyaltyBadge() {
            assertEquals("STAŁY KLIENT", shop.loyaltyBadge(7));
            assertEquals("", shop.loyaltyBadge(8));
            shop.loyaltyBadge(7);
            assertEquals(3, queries.get("orders"));
        }
    }

    @Nested
    @DisplayName("struktura kodu (czytana ze źródeł wariantu)")
    class Structure {
        @Test
        @DisplayName("drukarka etykiet zna budowę Customer/Address tylko w start (prawo Demeter)")
        void printerDoesNotWalkThroughCustomer() {
            String printer = Sources.read(Sources.dirOf(variantPackage()).resolve("ShippingLabelPrinter.java"));
            assertEquals(printerKnowsAddressStructure(), printer.contains(".address()"),
                    "ShippingLabelPrinter i order.customer().address()");
        }

        @Test
        @DisplayName("pośrednik CustomerDirectory istnieje do kroku 3, w kroku 4 nie ma po nim śladu w kodzie")
        void directoryPresenceFollowsSteps() {
            Path dir = Sources.dirOf(variantPackage());
            assertEquals(!directoryRemoved(), Files.exists(dir.resolve("CustomerDirectory.java")));
            if (directoryRemoved()) {
                List<Path> files = Sources.javaFiles(variantPackage());
                for (Path file : files) {
                    boolean usedInCode = Sources.read(file).lines()
                            .map(String::trim)
                            .filter(line -> !line.startsWith("*") && !line.startsWith("/"))
                            .anyMatch(line -> line.contains("CustomerDirectory"));
                    assertFalse(usedInCode, "odwołanie do CustomerDirectory w " + file);
                }
            } else {
                assertTrue(Files.exists(dir.resolve("CustomerDirectory.java")));
            }
        }
    }
}
