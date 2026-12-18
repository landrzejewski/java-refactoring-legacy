package pl.training.exercises.m7.ex10_warehouse_manager;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/ex10 start")
final class StartTest extends WarehouseContractTest {
    @Override
    protected Warehouse newWarehouse(Mailbox mailbox, StockJournal journal) {
        return new pl.training.exercises.m7.ex10_warehouse_manager.start.WarehouseManager(mailbox, journal);
    }
}
