package pl.training.workshop.m9.s01_boundaries;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.Ratchet;
import pl.training.support.SourceDependencies;

/**
 * Reguła punktów i granica między zamówieniami a lojalnością. Zachowanie (punkty, saldo, etap) jest identyczne
 * we wszystkich wariantach. Zmienia się tylko to, co moduł zamówień wie o wnętrzu lojalności:
 * test architektury sprawdza to zapadką ze stanem bazowym podawanym przez wariant.
 */
abstract class LoyaltyBoundaryContractTest {

    /** Hook wariantu: {@code new <wariant>.ShopApp()}. */
    protected abstract Shop newShop();

    /** Hook wariantu: pakiet wariantu dla {@code SourceDependencies}. */
    protected abstract String variantPackage();

    /**
     * Hook wariantu: znane naruszenia granicy, czyli typy lojalności inne niż {@code LoyaltyProgram}, których
     * używa moduł zamówień. Zapadka: lista może tylko maleć, w ostatnim kroku jest pusta.
     */
    protected abstract Set<String> knownBoundaryViolations();

    private int pointsForOrderOf(String total) {
        Shop shop = newShop();
        shop.markPaid(shop.placeOrder("C1", new BigDecimal(total)));
        return shop.pointsOf("C1");
    }

    @Nested
    @DisplayName("reguła punktów: 1 punkt za każde pełne 10 zł")
    class PointsRule {
        /** Łapie „uproszczenie” przy przenoszeniu: divide(TEN, 0, HALF_UP) albo Math.round daje 10. */
        @Test
        @DisplayName("99,99 zł daje 9 punktów - punkty nie są zaokrąglane w górę")
        void justBelowHundredEarnsNinePoints() {
            assertEquals(9, pointsForOrderOf("99.99"));
        }

        @Test
        @DisplayName("100,00 zł daje 10 punktów - granica przedziału")
        void hundredEarnsTenPoints() {
            assertEquals(10, pointsForOrderOf("100.00"));
        }

        @Test
        @DisplayName("9,99 zł nie daje punktów")
        void belowTenEarnsNothing() {
            assertEquals(0, pointsForOrderOf("9.99"));
        }

        @Test
        @DisplayName("punkty z kolejnych zamówień sumują się w księdze klienta")
        void pointsAccumulateInLedger() {
            Shop shop = newShop();
            shop.markPaid(shop.placeOrder("C1", new BigDecimal("150.00")));
            shop.markPaid(shop.placeOrder("C1", new BigDecimal("59.90")));
            shop.markPaid(shop.placeOrder("C2", new BigDecimal("300.00")));
            assertEquals(20, shop.pointsOf("C1"));
            assertEquals(30, shop.pointsOf("C2"));
        }
    }

    @Nested
    @DisplayName("opłacenie zamówienia")
    class Payment {
        @Test
        @DisplayName("opłacenie zmienia etap na PAID")
        void markPaidMovesToPaid() {
            Shop shop = newShop();
            String id = shop.placeOrder("C1", new BigDecimal("50.00"));
            assertEquals(OrderStatus.NEW, shop.statusOf(id));
            shop.markPaid(id);
            assertEquals(OrderStatus.PAID, shop.statusOf(id));
        }

        /** Łapie przeniesienie naliczania punktów przed sprawdzenie etapu zamówienia. */
        @Test
        @DisplayName("ponowne opłacenie jest odrzucone i nie nalicza punktów drugi raz")
        void secondPaymentIsRejectedAndEarnsNothing() {
            Shop shop = newShop();
            String id = shop.placeOrder("C1", new BigDecimal("120.00"));
            shop.markPaid(id);

            var error = assertThrows(IllegalStateException.class, () -> shop.markPaid(id));

            assertEquals("order O-1 is already paid", error.getMessage());
            assertEquals(12, shop.pointsOf("C1"));
        }
    }

    @Nested
    @DisplayName("granica modułów")
    class Boundary {
        @Test
        @DisplayName("zamówienia używają z lojalności tylko LoyaltyProgram - pozostałe użycia to znany stan bazowy")
        void ordersUseOnlyLoyaltyEntryPoint() {
            Set<String> violations = SourceDependencies.ofPackage(variantPackage())
                    .typeViolations(Map.of("orders", Set.of("loyalty.LoyaltyProgram")));
            Ratchet.check(violations, knownBoundaryViolations());
        }

        @Test
        @DisplayName("lojalność nie zależy od zamówień - nie ma cyklu")
        void loyaltyDoesNotDependOnOrders() {
            var dependencies = SourceDependencies.ofPackage(variantPackage());
            assertFalse(dependencies.dependencies().contains("loyalty -> orders"));
            assertEquals(Set.of(), dependencies.cycles());
        }
    }
}
