package pl.training.exercises.m7.ex01_low_stock_alert;

import java.time.Clock;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

import org.junit.jupiter.api.DisplayName;

import pl.training.exercises.m7.ex01_low_stock_alert.start.LowStockAlertJob;

@DisplayName("m7/ex01 start")
final class StartTest extends LowStockAlertContractTest {
    @Override
    protected Runnable productionJob() {
        return new LowStockAlertJob();
    }

    /**
     * Start nie ma szwów, więc testy zachowania są pomijane. Gdy dodasz konstruktor ze szwami, zwróć tu
     * {@code new LowStockAlertJob(warehouse, clock, sms::accept)}.
     */
    @Override
    protected Runnable newJob(Supplier<WarehouseDb> warehouse, Clock clock, BiConsumer<String, String> sms) {
        return null;
    }
}
