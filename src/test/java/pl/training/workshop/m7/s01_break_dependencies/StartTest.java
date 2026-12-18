package pl.training.workshop.m7.s01_break_dependencies;

import java.time.Clock;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m7.s01_break_dependencies.start.PaymentReminder;

@DisplayName("m7/s01 start")
final class StartTest extends PaymentReminderContractTest {
    @Override
    protected Runnable productionReminder() {
        return new PaymentReminder();
    }

    /** Start nie ma żadnego szwu: bazy, zegara ani poczty nie da się podstawić. Testy zachowania są pomijane. */
    @Override
    protected Runnable newReminder(Supplier<ShopDatabase> databases, Clock clock, BiConsumer<String, String> mail) {
        return null;
    }
}
