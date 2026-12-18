package pl.training.exercises.m7.ex13_first_bin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;

/**
 * Zachowanie wyszukiwania lokacji, wspólne dla start (Twój kod) i solution. Dziennik zdarzeń rejestruje
 * zakładanie i zwalnianie blokady, a licznik {@code inspected} - obejrzane lokacje, więc widać, co dzieje się
 * przed {@code return} i po nim.
 */
abstract class WarehouseContractTest {
    private final EventLog log = new EventLog();

    private final BinLock lock = new BinLock() {
        @Override
        public void lock() {
            log.record("lock");
        }

        @Override
        public void unlock() {
            log.record("unlock");
        }
    };

    private static final List<Bin> BINS = List.of(
            new Bin("A-01", 2),
            new Bin("A-02", 5),
            new Bin("B-01", 12),
            new Bin("B-02", 40));

    protected abstract BinFinder newWarehouse(List<Bin> bins, BinLock lock);

    /**
     * Hook świadomej zmiany zachowania. Start po wyjątku NIE zwalnia blokady. Zwolnienie w {@code finally}
     * to poprawka, a nie refaktoryzacja: osobny krok, w którym podklasa zmienia ten hook na {@code true}.
     */
    protected boolean releasesLockOnFailure() {
        return false;
    }

    @Test
    @DisplayName("zwraca pierwszą lokację, w której mieści się ilość")
    void firstBinWithEnoughSpace() {
        assertEquals(Optional.of("B-01"), newWarehouse(BINS, lock).firstBinWithCapacity(10));
    }

    @Test
    @DisplayName("granica: wolne miejsca równe ilości wystarczają (>=, nie >)")
    void exactCapacityIsEnough() {
        assertEquals(Optional.of("A-02"), newWarehouse(BINS, lock).firstBinWithCapacity(5));
    }

    @Test
    @DisplayName("brak miejsca: pusty wynik i obejrzane wszystkie lokacje")
    void noBinInspectsAll() {
        BinFinder warehouse = newWarehouse(BINS, lock);
        assertEquals(Optional.empty(), warehouse.firstBinWithCapacity(100));
        assertEquals(4, warehouse.inspected());
    }

    /** Łapie {@code return} przed {@code inspected++}: trafiona lokacja nie zostałaby policzona. */
    @Test
    @DisplayName("trafienie na trzeciej lokacji liczy 3 obejrzane")
    void hitCountsInspectedBin() {
        BinFinder warehouse = newWarehouse(BINS, lock);
        warehouse.firstBinWithCapacity(10);
        assertEquals(3, warehouse.inspected());
    }

    /** Łapie wczesny {@code return} w metodzie, w której {@code unlock()} stoi po pętli. */
    @Test
    @DisplayName("blokada zwolniona po trafieniu")
    void lockReleasedAfterHit() {
        newWarehouse(BINS, lock).firstBinWithCapacity(1);
        assertEquals(List.of("lock", "unlock"), log.events());
    }

    @Test
    @DisplayName("blokada zwolniona, gdy nic nie znaleziono")
    void lockReleasedAfterMiss() {
        newWarehouse(BINS, lock).firstBinWithCapacity(100);
        assertEquals(List.of("lock", "unlock"), log.events());
    }

    /**
     * Pułapka {@code finally}: start po wyjątku (lokacja w inwentaryzacji) nie zwalnia blokady. Przeniesienie
     * {@code unlock()} do {@code finally} zmienia to zachowanie - dlatego test rozgałęzia się na hooku.
     */
    @Test
    @DisplayName("wyjątek w trakcie szukania: blokada zwolniona tylko po świadomej zmianie (hook)")
    void failureAndLock() {
        List<Bin> withStocktake = List.of(new Bin("A-01", 2), new Bin("A-02", null), new Bin("B-01", 12));
        BinFinder warehouse = newWarehouse(withStocktake, lock);
        assertThrows(NullPointerException.class, () -> warehouse.firstBinWithCapacity(10));
        List<String> expected = releasesLockOnFailure() ? List.of("lock", "unlock") : List.of("lock");
        assertEquals(expected, log.events());
    }
}
