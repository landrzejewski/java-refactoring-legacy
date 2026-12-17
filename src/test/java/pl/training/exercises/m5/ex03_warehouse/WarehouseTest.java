package pl.training.exercises.m5.ex03_warehouse;

import org.junit.jupiter.api.Nested;

/** Uruchom tę klasę: grupa Start sprawdza Twój kod, grupa Solution - rozwiązanie wzorcowe. */
class WarehouseTest {

    @Nested
    class Start extends WarehouseContract {
        @Override
        protected WarehouseService warehouse() {
            return new pl.training.exercises.m5.ex03_warehouse.start.Warehouse();
        }
    }

    @Nested
    class Solution extends WarehouseContract {
        @Override
        protected WarehouseService warehouse() {
            return new pl.training.exercises.m5.ex03_warehouse.solution.Warehouse();
        }
    }
}
