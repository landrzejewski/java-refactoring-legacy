package pl.training.workshop.m2.s08_seams;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.function.BiConsumer;

import org.junit.jupiter.api.DisplayName;

/** Krok 1: punkt aktywacji to podklasa testowa (rozwiązanie przejściowe) nadpisująca trzy metody protected. */
@DisplayName("m2/s08 step1")
final class Step1Test extends SeamsContractTest {
    @Override
    protected SalesReport newProductionReport() {
        return new pl.training.workshop.m2.s08_seams.step1.DailySalesReport();
    }

    @Override
    protected boolean hasSeams() {
        return true;
    }

    @Override
    protected SalesReport seamedReport(TestSalesDb db, Clock clock, BiConsumer<String, String> outbox) {
        return new pl.training.workshop.m2.s08_seams.step1.DailySalesReport() {
            @Override
            protected List<Sale> loadSales(LocalDate day) {
                return db.open().salesOf(day);
            }

            @Override
            protected LocalDate today() {
                return LocalDate.now(clock);
            }

            @Override
            protected void deliver(String to, String report) {
                outbox.accept(to, report);
            }
        };
    }
}
