package pl.training.workshop.m3.s02a_srp;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Kontrakt sceny m3/s02a. Testy księgowości i testy sprzedaży są osobne, bo odpowiadają przed różnymi
 * aktorami. Krok 3 to zmiana zlecona przez sprzedaż (hook {@link #rankingIncludesShipping()}).
 */
abstract class ReportsContractTest {
    private static final List<Order> ORDERS = List.of(
            new Order("Z1", "Ekspres", new BigDecimal("100.00"), new BigDecimal("20.00")),
            new Order("Z2", "Młynek", new BigDecimal("90.00"), new BigDecimal("0.00")),
            new Order("Z3", "Filtr", new BigDecimal("30.00"), new BigDecimal("0.00")));

    protected abstract RevenueReport accounting();

    protected abstract BestsellerReport sales();

    /** Hook: czy ranking wlicza koszt dostawy (zmiana zlecona przez sprzedaż - dopiero step3). */
    protected boolean rankingIncludesShipping() {
        return false;
    }

    /**
     * Pułapka SRP: sprzedaż prosi o wliczenie dostawy do rankingu. Gdy zmiana trafi do wspólnego
     * {@code netValue}, testy rankingu przechodzą, a przychód księgowości rośnie po cichu do 220.00.
     * Ten test należy do księgowości i nie zależy od hooka - przychód ma zostać bez dostawy w KAŻDYM wariancie.
     */
    @Test
    @DisplayName("księgowość: przychód bez kosztu dostawy")
    void revenueExcludesShipping() {
        assertEquals(new BigDecimal("200.00"), accounting().revenue(ORDERS));
    }

    @Test
    @DisplayName("księgowość: brak zamówień to przychód zero")
    void emptyRevenue() {
        assertEquals(BigDecimal.ZERO, accounting().revenue(List.of()));
    }

    @Test
    @DisplayName("sprzedaż: ranking produktów według reguły działu sprzedaży")
    void bestsellerRanking() {
        Map<String, BigDecimal> ranking = sales().bestsellers(ORDERS);
        if (rankingIncludesShipping()) {
            assertEquals(List.of("Ekspres", "Młynek", "Filtr"), List.copyOf(ranking.keySet()));
            assertEquals(new BigDecimal("100.00"), ranking.get("Ekspres"));
        } else {
            assertEquals(List.of("Młynek", "Ekspres", "Filtr"), List.copyOf(ranking.keySet()));
            assertEquals(new BigDecimal("80.00"), ranking.get("Ekspres"));
        }
    }

    @Test
    @DisplayName("sprzedaż: przy remisie kolejność alfabetyczna")
    void tieIsAlphabetical() {
        List<Order> tie = List.of(
                new Order("Z1", "Waga", new BigDecimal("50.00"), new BigDecimal("0.00")),
                new Order("Z2", "Czajnik", new BigDecimal("50.00"), new BigDecimal("0.00")));
        assertEquals(List.of("Czajnik", "Waga"), List.copyOf(sales().bestsellers(tie).keySet()));
    }
}
