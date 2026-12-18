package pl.training.exercises.m9.ex03_pricing_module;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.Ratchet;
import pl.training.support.SourceDependencies;

/**
 * Kontrakt ćwiczenia m9/ex03: strona produktu i koszyk podają tę samą cenę w każdym wariancie, a granice
 * modułów pilnuje lista dozwolonych typów z zapadką (slajd 9.3).
 */
abstract class PricingModuleContractTest {
    private static final LocalDate LAST_DAY = LocalDate.of(2026, 12, 24);

    /** Katalog i koszyk mogą używać z modułu cen tylko jego wejścia i modelu opublikowanego. */
    static final Map<String, Set<String>> ALLOWED = Map.of(
            "catalog", Set.of("pricing.Pricing", "pricing.PriceQuote"),
            "cart", Set.of("pricing.Pricing", "pricing.PriceQuote"),
            "pricing", Set.of());

    /** Hook: nowy sklep w danym wariancie (zawsze przez {@code new StoreApp()}). */
    protected abstract Storefront newStore();

    /** Hook: pakiet wariantu. */
    protected abstract String variantPackage();

    /** Hook: stan bazowy zapadki. Po każdym przeniesieniu usuwaj z niego naprawione wpisy. */
    protected abstract Set<String> knownViolations();

    /** Hook: wejścia modułów, np. {@code "pricing.Pricing"} - dopisz, gdy je utworzysz. */
    protected List<String> moduleEntryPoints() {
        return List.of();
    }

    private Storefront mugOnPromotion() {
        Storefront store = newStore();
        store.addProduct("K1", "Kubek");
        store.changePrice("K1", new BigDecimal("19.99"));
        store.startPromotion("K1", new BigDecimal("14.99"), LAST_DAY);
        return store;
    }

    @Nested
    @DisplayName("ceny")
    class Prices {
        @Test
        @DisplayName("cena regularna na stronie produktu")
        void regularPriceOnPage() {
            Storefront store = newStore();
            store.addProduct("K1", "Kubek");
            store.changePrice("K1", new BigDecimal("19.99"));

            assertEquals("Kubek | 19.99 zł", store.productPage("K1", LAST_DAY));
        }

        @Test
        @DisplayName("promocja obowiązuje w ostatnim dniu włącznie")
        void promotionValidOnLastDay() {
            assertEquals("Kubek | 14.99 zł (promocja do 2026-12-24)", mugOnPromotion().productPage("K1", LAST_DAY));
        }

        @Test
        @DisplayName("dzień po promocji wraca cena regularna")
        void promotionEndsDayAfterLastDay() {
            assertEquals("Kubek | 19.99 zł", mugOnPromotion().productPage("K1", LAST_DAY.plusDays(1)));
        }

        @Test
        @DisplayName("koszyk liczy tę samą cenę co strona produktu, także w ostatnim dniu promocji")
        void cartAgreesWithPage() {
            Storefront store = mugOnPromotion();

            assertEquals(new BigDecimal("44.97"), store.cartLine("K1", 3, LAST_DAY));
            assertEquals(new BigDecimal("59.97"), store.cartLine("K1", 3, LAST_DAY.plusDays(1)));
        }

        @Test
        @DisplayName("produkt bez ceny: strona mówi „cena niedostępna”, koszyk zgłasza błąd")
        void productWithoutPrice() {
            Storefront store = newStore();
            store.addProduct("K2", "Talerz");

            assertEquals("Talerz | cena niedostępna", store.productPage("K2", LAST_DAY));
            var error = assertThrows(IllegalStateException.class, () -> store.cartLine("K2", 1, LAST_DAY));
            assertEquals("no price for K2", error.getMessage());
        }

        @Test
        @DisplayName("zmiana ceny regularnej nie kasuje trwającej promocji")
        void priceChangeKeepsPromotion() {
            Storefront store = mugOnPromotion();
            store.changePrice("K1", new BigDecimal("21.99"));

            assertEquals("Kubek | 14.99 zł (promocja do 2026-12-24)", store.productPage("K1", LAST_DAY));
            assertEquals("Kubek | 21.99 zł", store.productPage("K1", LAST_DAY.plusDays(1)));
        }
    }

    @Nested
    @DisplayName("granice modułów")
    class Boundaries {
        @Test
        @DisplayName("naruszenia listy dozwolonych typów zgadzają się ze stanem bazowym (zapadka)")
        void violationsMatchBaseline() {
            Ratchet.check(SourceDependencies.ofPackage(variantPackage()).typeViolations(ALLOWED), knownViolations());
        }

        /** Łapie pułapkę ćwiczenia: wejście modułu z metodami find/save/update to dostęp do tabeli pod inną nazwą. */
        @Test
        @DisplayName("wejście modułu ma operacje dziedzinowe, a nie find/save/update/delete")
        void moduleEntryPointsOfferDomainOperations() throws ClassNotFoundException {
            for (String entryPoint : moduleEntryPoints()) {
                Class<?> type = Class.forName(variantPackage() + "." + entryPoint);
                for (Method method : type.getDeclaredMethods()) {
                    if (Modifier.isPublic(method.getModifiers())) {
                        assertFalse(method.getName().matches("(find|save|update|delete).*"),
                                entryPoint + "." + method.getName() + " to CRUD, a nie operacja dziedzinowa");
                        Class<?> returned = method.getReturnType();
                        assertTrue(returned.isPrimitive() || returned.isRecord()
                                        || returned.getPackageName().startsWith("java."),
                                entryPoint + "." + method.getName() + " zwraca wewnętrzną klasę "
                                        + returned.getSimpleName());
                    }
                }
            }
        }
    }
}
