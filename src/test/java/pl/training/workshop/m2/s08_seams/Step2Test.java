package pl.training.workshop.m2.s08_seams;

import java.time.Clock;
import java.util.function.BiConsumer;

import org.junit.jupiter.api.DisplayName;

/** Krok 2: baza i zegar przez konstruktor; wysyłkę nadal przechwytuje podklasa testowa (do kroku 3). */
@DisplayName("m2/s08 step2")
final class Step2Test extends SeamsContractTest {
    @Override
    protected SalesReport newProductionReport() {
        return new pl.training.workshop.m2.s08_seams.step2.DailySalesReport();
    }

    @Override
    protected boolean hasSeams() {
        return true;
    }

    @Override
    protected SalesReport seamedReport(TestSalesDb db, Clock clock, BiConsumer<String, String> outbox) {
        return new pl.training.workshop.m2.s08_seams.step2.DailySalesReport(() -> db.open()::salesOf, clock) {
            @Override
            protected void deliver(String to, String report) {
                outbox.accept(to, report);
            }
        };
    }
}
