package pl.training.exercises.m6.ex15b_fulfilment_items;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.Sources;

/** Zachowanie planowania realizacji. Wspólne dla start (Twój kod) i solution. */
abstract class FulfilmentContractTest {
    static final CartEntry PHONE = CartEntry.physical("PHONE-1", 1, 400);
    static final CartEntry CABLES = CartEntry.physical("CABLE-1", 3, 30);
    static final CartEntry EBOOK = CartEntry.digital("EBOOK-1");
    static final CartEntry INSTALL = CartEntry.service("INSTALL-TV", true);
    static final CartEntry CONSULT = CartEntry.service("CONSULT-1", false);

    protected abstract Fulfilment newFulfilment();

    /** Hook: wariant z hierarchią sealed i switch zamiast instanceof (solution). */
    protected boolean sealedHierarchy() {
        return false;
    }

    private String variantCode(String file) {
        Path path = Sources.dirOf(newFulfilment().getClass().getPackageName()).resolve(file);
        return Sources.read(path).replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("//[^\\n]*", "");
    }

    @Nested
    @DisplayName("waga do wysyłki")
    class Weight {
        @Test
        @DisplayName("produkt fizyczny: ilość × waga + 50 g opakowania na linię")
        void physicalIncludesPackaging() {
            assertEquals(140, newFulfilment().shippingWeight(CABLES));
        }

        /** Łapie: „naprawienie” opakowania przy zerowej ilości przy okazji refaktoryzacji. */
        @Test
        @DisplayName("zerowa ilość: samo opakowanie (zachowanie zastane)")
        void zeroQuantityStillCountsPackaging() {
            assertEquals(50, newFulfilment().shippingWeight(CartEntry.physical("MUG-1", 0, 350)));
        }

        @Test
        @DisplayName("plik do pobrania i usługa nic nie ważą")
        void digitalAndServiceWeighNothing() {
            assertEquals(0, newFulfilment().shippingWeight(EBOOK));
            assertEquals(0, newFulfilment().shippingWeight(INSTALL));
        }
    }

    @Nested
    @DisplayName("kanał realizacji")
    class Channel {
        @Test
        @DisplayName("produkt fizyczny: magazyn")
        void physicalGoesToWarehouse() {
            assertEquals("WAREHOUSE", newFulfilment().fulfilmentChannel(PHONE));
        }

        @Test
        @DisplayName("plik do pobrania: e-mail")
        void digitalGoesByEmail() {
            assertEquals("EMAIL", newFulfilment().fulfilmentChannel(EBOOK));
        }

        /**
         * Łapie: zgubienie warunku przy przenoszeniu do {@code switch} (jedno {@code case ServiceBooking}).
         * W łańcuchu instanceof o wyniku decydowała kolejność sprawdzeń, w switch decyduje strażnik {@code when}.
         */
        @Test
        @DisplayName("usługa u klienta: technik, a nie kalendarz")
        void serviceAtCustomerAddressNeedsTechnician() {
            assertEquals("TECHNICIAN", newFulfilment().fulfilmentChannel(INSTALL));
        }

        @Test
        @DisplayName("usługa w salonie: kalendarz")
        void serviceInStoreGoesToCalendar() {
            assertEquals("CALENDAR", newFulfilment().fulfilmentChannel(CONSULT));
        }
    }

    @Nested
    @DisplayName("plan koszyka")
    class Plan {
        @Test
        @DisplayName("linie w kolejności koszyka i łączna waga")
        void mixedCartPlan() {
            assertEquals("""
                    EBOOK-1 -> EMAIL (0 g)
                    PHONE-1 -> WAREHOUSE (450 g)
                    INSTALL-TV -> TECHNICIAN (0 g)
                    CABLE-1 -> WAREHOUSE (140 g)
                    RAZEM: 590 g""", newFulfilment().plan(List.of(EBOOK, PHONE, INSTALL, CABLES)));
        }

        @Test
        @DisplayName("pusty koszyk")
        void emptyCart() {
            assertEquals("RAZEM: 0 g", newFulfilment().plan(List.of()));
        }
    }

    @Nested
    @DisplayName("struktura (tylko rozwiązanie)")
    class Structure {
        /** Łapie: default w switch po hierarchii sealed - nowy rodzaj pozycji przeszedłby po cichu. */
        @Test
        @DisplayName("CartItem jest sealed, planer nie ma instanceof ani default")
        void sealedWithoutInstanceofAndDefault() {
            assumeTrue(sealedHierarchy(), "start ma jeszcze łańcuchy instanceof");
            assertTrue(variantCode("CartItem.java").contains("sealed interface CartItem permits"));
            String planner = variantCode("FulfilmentPlanner.java");
            assertFalse(planner.contains("instanceof"));
            assertFalse(planner.contains("default"));
        }
    }
}
