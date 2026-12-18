package pl.training.exercises.m7.ex13_first_bin;

import java.util.List;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/ex13 start")
final class StartTest extends WarehouseContractTest {
    @Override
    protected BinFinder newWarehouse(List<Bin> bins, BinLock lock) {
        return new pl.training.exercises.m7.ex13_first_bin.start.Warehouse(bins, lock);
    }
}
