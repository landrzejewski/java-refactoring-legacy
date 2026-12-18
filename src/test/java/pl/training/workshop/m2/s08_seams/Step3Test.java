package pl.training.workshop.m2.s08_seams;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.time.Clock;
import java.util.Arrays;
import java.util.List;
import java.util.function.BiConsumer;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.workshop.m2.s08_seams.step3.DailySalesReport;

/** Krok 3: wszystkie zależności przez konstruktor, podklasa testowa usunięta. */
@DisplayName("m2/s08 step3")
final class Step3Test extends SeamsContractTest {
    @Override
    protected SalesReport newProductionReport() {
        return new DailySalesReport();
    }

    @Override
    protected boolean hasSeams() {
        return true;
    }

    @Override
    protected SalesReport seamedReport(TestSalesDb db, Clock clock, BiConsumer<String, String> outbox) {
        return new DailySalesReport(() -> db.open()::salesOf, clock, outbox::accept);
    }

    @Test
    @DisplayName("rozwiązania przejściowe usunięte: żadnej metody protected do nadpisywania w teście")
    void noProtectedTestHooksLeft() {
        List<String> protectedMethods = Arrays.stream(DailySalesReport.class.getDeclaredMethods())
                .filter(m -> Modifier.isProtected(m.getModifiers()))
                .map(Method::getName)
                .toList();
        assertEquals(List.of(), protectedMethods);
    }
}
