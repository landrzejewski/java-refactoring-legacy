package pl.training.exercises.m2.ex08_stock_reorder;

import java.time.Clock;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

import org.junit.jupiter.api.DisplayName;

import pl.training.exercises.m2.ex08_stock_reorder.solution.NightlyStockReorder;
import pl.training.exercises.m2.ex08_stock_reorder.solution.StockSource;

@DisplayName("m2/ex08 solution")
final class SolutionTest extends ReorderContractTest {
    @Override
    protected ReorderJob newProductionJob() {
        return new NightlyStockReorder();
    }

    @Override
    protected boolean hasSeams() {
        return true;
    }

    @Override
    protected ReorderJob seamedJob(Supplier<List<StockLevel>> db, Clock clock, BiConsumer<String, String> edi) {
        return new NightlyStockReorder(() -> levelsOf(db), clock, edi::accept);
    }

    /** Każde wywołanie fabryki to jedno „otwarcie bazy” - liczy je klasa kontraktu. */
    private static StockSource levelsOf(Supplier<List<StockLevel>> db) {
        List<StockLevel> levels = db.get();
        return () -> levels;
    }
}
