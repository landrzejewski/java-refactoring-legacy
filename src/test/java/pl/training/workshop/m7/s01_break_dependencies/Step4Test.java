package pl.training.workshop.m7.s01_break_dependencies;

import java.time.Clock;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.workshop.m7.s01_break_dependencies.step4.MailSender;
import pl.training.workshop.m7.s01_break_dependencies.step4.PaymentReminder;

@DisplayName("m7/s01 step4")
final class Step4Test extends PaymentReminderContractTest {
    @Override
    protected Runnable productionReminder() {
        return new PaymentReminder();
    }

    /** Parameterize Constructor: zależności przekazane przez konstruktor (punkt aktywacji szwów). */
    @Override
    protected Runnable newReminder(Supplier<ShopDatabase> databases, Clock clock, BiConsumer<String, String> mail) {
        return new PaymentReminder(databases, clock, mail::accept);
    }

    @Test
    @DisplayName("MailSender deklaruje dokładnie jedną metodę (send)")
    void mailSenderHasExactlyOneMethod() {
        assertSingleMethodInterface(MailSender.class);
    }
}
