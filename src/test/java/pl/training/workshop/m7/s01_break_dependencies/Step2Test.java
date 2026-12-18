package pl.training.workshop.m7.s01_break_dependencies;

import java.time.Clock;
import java.time.LocalDate;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.workshop.m7.s01_break_dependencies.step2.PaymentReminder;

@DisplayName("m7/s01 step2")
final class Step2Test extends PaymentReminderContractTest {
    @Override
    protected Runnable productionReminder() {
        return new PaymentReminder();
    }

    /** Subclass and Override: podklasa testowa nadpisuje trzy chronione metody. Test zna wnętrze klasy. */
    @Override
    protected Runnable newReminder(Supplier<ShopDatabase> databases, Clock clock, BiConsumer<String, String> mail) {
        return new PaymentReminder() {
            @Override
            protected ShopDatabase openDatabase() {
                return databases.get();
            }

            @Override
            protected LocalDate today() {
                return LocalDate.now(clock);
            }

            @Override
            protected void send(String to, String text) {
                mail.accept(to, text);
            }
        };
    }

    @Test
    @DisplayName("MailSender deklaruje dokładnie jedną metodę (send)")
    void mailSenderHasExactlyOneMethod() {
        assertSingleMethodInterface(pl.training.workshop.m7.s01_break_dependencies.step2.MailSender.class);
    }
}
