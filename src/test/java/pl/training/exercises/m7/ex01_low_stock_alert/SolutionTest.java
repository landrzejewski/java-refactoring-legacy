package pl.training.exercises.m7.ex01_low_stock_alert;

import java.time.Clock;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.exercises.m7.ex01_low_stock_alert.solution.LowStockAlertJob;
import pl.training.exercises.m7.ex01_low_stock_alert.solution.SmsSender;

@DisplayName("m7/ex01 solution")
final class SolutionTest extends LowStockAlertContractTest {
    @Override
    protected Runnable productionJob() {
        return new LowStockAlertJob();
    }

    @Override
    protected Runnable newJob(Supplier<WarehouseDb> warehouse, Clock clock, BiConsumer<String, String> sms) {
        return new LowStockAlertJob(warehouse, clock, sms::accept);
    }

    @Test
    @DisplayName("SmsSender deklaruje dokładnie jedną metodę (send)")
    void smsSenderHasExactlyOneMethod() {
        assertSingleMethodInterface(SmsSender.class);
    }
}
