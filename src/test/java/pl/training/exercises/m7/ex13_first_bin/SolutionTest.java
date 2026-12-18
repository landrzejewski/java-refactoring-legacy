package pl.training.exercises.m7.ex13_first_bin;

import java.util.List;

import org.junit.jupiter.api.DisplayName;

/** Rozwiązanie zawiera krok 4: świadome zwolnienie blokady po wyjątku, więc hook jest odwrócony. */
@DisplayName("m7/ex13 solution")
final class SolutionTest extends WarehouseContractTest {
    @Override
    protected BinFinder newWarehouse(List<Bin> bins, BinLock lock) {
        return new pl.training.exercises.m7.ex13_first_bin.solution.Warehouse(bins, lock);
    }

    @Override
    protected boolean releasesLockOnFailure() {
        return true;
    }
}
