package pl.training.workshop.m9.s03_packages_to_modules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.Ratchet;
import pl.training.support.SourceDependencies;

/**
 * Kontrakt sceny m9/s03. Zachowanie sklepu (rezerwacja stanu i punkty) jest identyczne w każdym wariancie,
 * bo testy używają wyłącznie publicznego wejścia {@code ShopApp} i kontraktu {@link Shop}. Zmienia się tylko
 * struktura, a tę sprawdza test listy dozwolonych zależności z zapadką (slajd 9.3, „Egzekwowanie granic”).
 */
abstract class ShopModulesContractTest {
    /**
     * Lista dozwolonych typów: moduł zamówień może używać z innych modułów tylko ich wejść i modelu
     * opublikowanego. Każda nowa zależność wymaga zmiany tej listy - decyzja staje się widoczna w przeglądzie.
     */
    static final Map<String, Set<String>> ALLOWED = Map.of(
            "orders", Set.of("inventory.Inventory", "inventory.StockLevel", "loyalty.Loyalty"),
            "inventory", Set.of(),
            "loyalty", Set.of());

    /** Hook: nowy sklep w danym wariancie (zawsze przez {@code new ShopApp()}). */
    protected abstract Shop newShop();

    /** Hook: pakiet wariantu, np. {@code "pl.training.workshop.m9.s03_packages_to_modules.step2"}. */
    protected abstract String variantPackage();

    /** Hook: stan bazowy zapadki - naruszenia listy dozwolonych typów, które wariant jeszcze ma. */
    protected abstract Set<String> knownViolations();

    /** Hook: wejścia modułów istniejące w wariancie (np. {@code "inventory.Inventory"}); start i krok 1 nie mają żadnych. */
    protected List<String> moduleEntryPoints() {
        return List.of();
    }

    private Shop shopWithStock(int stock) {
        Shop shop = newShop();
        shop.receiveStock("P1", stock);
        return shop;
    }

    @Nested
    @DisplayName("zachowanie sklepu")
    class Behaviour {
        @Test
        @DisplayName("złożenie zamówienia rezerwuje stan i nalicza punkty")
        void placingOrderReservesStockAndAwardsPoints() {
            Shop shop = shopWithStock(10);

            String id = shop.placeOrder("C1", "P1", 3, new BigDecimal("45.00"));

            assertEquals("ZAM-1", id);
            assertEquals(7, shop.availableStock("P1"));
            assertEquals(13, shop.pointsOf("C1"));
        }

        @Test
        @DisplayName("punkty tylko za pełne 10 zł: 99,99 zł daje 9, 100,00 zł daje 10")
        void pointsOnlyForFullTens() {
            Shop shop = shopWithStock(10);

            shop.placeOrder("C1", "P1", 1, new BigDecimal("99.99"));
            shop.placeOrder("C2", "P1", 1, new BigDecimal("100.00"));

            assertEquals(9, shop.pointsOf("C1"));
            assertEquals(10, shop.pointsOf("C2"));
        }

        @Test
        @DisplayName("punkty kolejnych zamówień sumują się na koncie klienta")
        void pointsAccumulate() {
            Shop shop = shopWithStock(10);

            shop.placeOrder("C1", "P1", 1, new BigDecimal("50.00"));
            shop.placeOrder("C1", "P1", 2, new BigDecimal("15.00"));

            assertEquals(8, shop.pointsOf("C1"));
        }

        @Test
        @DisplayName("brak towaru: wyjątek „out of stock”, stan i punkty bez zmian")
        void outOfStockChangesNothing() {
            Shop shop = shopWithStock(2);

            var error = assertThrows(IllegalStateException.class,
                    () -> shop.placeOrder("C1", "P1", 3, new BigDecimal("45.00")));

            assertEquals("out of stock P1", error.getMessage());
            assertEquals(2, shop.availableStock("P1"));
            assertEquals(0, shop.pointsOf("C1"));
        }

        @Test
        @DisplayName("można zamówić dokładnie tyle, ile jest na stanie")
        void wholeStockCanBeOrdered() {
            Shop shop = shopWithStock(3);

            shop.placeOrder("C1", "P1", 3, new BigDecimal("1.00"));

            assertEquals(0, shop.availableStock("P1"));
        }

        @Test
        @DisplayName("nieznany produkt to brak towaru")
        void unknownProductIsOutOfStock() {
            Shop shop = newShop();

            var error = assertThrows(IllegalStateException.class,
                    () -> shop.placeOrder("C1", "X9", 1, BigDecimal.ONE));

            assertEquals("out of stock X9", error.getMessage());
            assertEquals(0, shop.availableStock("X9"));
        }
    }

    @Nested
    @DisplayName("granice modułów")
    class Boundaries {
        @Test
        @DisplayName("naruszenia listy dozwolonych typów zgadzają się ze stanem bazowym (zapadka)")
        void violationsMatchBaseline() {
            var dependencies = SourceDependencies.ofPackage(variantPackage());
            Ratchet.check(dependencies.typeViolations(ALLOWED), knownViolations());
        }

        @Test
        @DisplayName("wejście modułu udostępnia operacje dziedzinowe, a nie find/save/update/delete")
        void moduleEntryPointsOfferDomainOperations() throws ClassNotFoundException {
            for (String entryPoint : moduleEntryPoints()) {
                Class<?> type = Class.forName(variantPackage() + "." + entryPoint);
                for (Method method : type.getDeclaredMethods()) {
                    if (Modifier.isPublic(method.getModifiers())) {
                        assertFalse(method.getName().matches("(find|save|update|delete).*"),
                                entryPoint + "." + method.getName() + " to CRUD, a nie operacja dziedzinowa");
                        assertTrue(method.getReturnType().isPrimitive() || method.getReturnType().isRecord()
                                        || method.getReturnType().getPackageName().startsWith("java."),
                                entryPoint + "." + method.getName() + " zwraca wewnętrzną klasę modułu "
                                        + method.getReturnType().getSimpleName());
                    }
                }
            }
        }
    }
}
