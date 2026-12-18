package pl.training.workshop.m3.s02d_isp;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.Sources;

/** Kontrakt sceny m3/s02d. Zachowanie się nie zmienia; zmieniają się typy, od których zależą klienci. */
abstract class BillingContractTest {
    private static final Clock MARCH_1 = Clock.fixed(Instant.parse("2026-03-01T10:00:00Z"), ZoneOffset.UTC);
    private static final List<String> CLIENTS = List.of("OrderFulfilment", "DebtCollection", "MonthlyReport");

    protected abstract BillingDesk billing(Clock clock);

    /**
     * Hook: windykacja z dublerem, który zwraca podane faktury. W start i step1 dubler musi implementować
     * cały {@code InvoiceService} (cztery metody, trzy z nich rzucają wyjątek). Od step2 to lambda.
     */
    protected abstract Reminders debtCollectionOver(List<Invoice> unpaid);

    protected abstract String variantPackage();

    /** Hook: klienci, których konstruktor przyjmuje jeszcze gruby {@code InvoiceService}. */
    protected abstract Set<String> clientsOnFatInterface();

    @Nested
    @DisplayName("zachowanie klientów faktur")
    class Behaviour {
        @Test
        @DisplayName("obsługa zamówień wystawia fakturę z numerem i terminem 14 dni")
        void fulfilIssuesInvoice() {
            Invoice invoice = billing(MARCH_1).fulfil(new Order("Z1", new BigDecimal("123.00")));
            assertEquals(new Invoice(new InvoiceId("FV/2026/1"), "Z1", new BigDecimal("123.00"),
                    LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 15), false), invoice);
        }

        @Test
        @DisplayName("raport miesięczny widzi korektę z obsługi zamówień")
        void revenueSeesCorrection() {
            BillingDesk billing = billing(MARCH_1);
            Invoice first = billing.fulfil(new Order("Z1", new BigDecimal("123.00")));
            billing.fulfil(new Order("Z2", new BigDecimal("77.00")));
            billing.correct(first.id(), new Correction(new BigDecimal("100.00"), "rabat po reklamacji"));
            assertEquals(new BigDecimal("177.00"), billing.revenue(YearMonth.of(2026, 3)));
            assertEquals(BigDecimal.ZERO, billing.revenue(YearMonth.of(2026, 2)));
        }

        /**
         * Pułapka przy przełączaniu klientów: wszystkie role musi pełnić TEN SAM obiekt. Jeśli przy zmianie typu
         * windykacji ktoś utworzy dla niej nowy {@code InvoiceRegistry}, lista nieopłaconych będzie pusta.
         */
        @Test
        @DisplayName("windykacja widzi faktury wystawione przez obsługę zamówień")
        void debtCollectionSeesIssuedInvoices() {
            BillingDesk billing = billing(MARCH_1);
            billing.fulfil(new Order("Z1", new BigDecimal("123.00")));
            Invoice paid = billing.fulfil(new Order("Z2", new BigDecimal("77.00")));
            billing.markPaid(paid.id());
            assertEquals(List.of("Przypomnienie: FV/2026/1 na 123.00 zł, termin minął 2026-03-15"),
                    billing.reminders(LocalDate.of(2026, 3, 16)));
        }

        @Test
        @DisplayName("w dniu terminu nie ma jeszcze przypomnienia (isBefore, nie !isAfter)")
        void noReminderOnDueDate() {
            BillingDesk billing = billing(MARCH_1);
            billing.fulfil(new Order("Z1", new BigDecimal("123.00")));
            assertEquals(List.of(), billing.reminders(LocalDate.of(2026, 3, 15)));
        }
    }

    @Test
    @DisplayName("windykację da się przetestować z dublerem, bez implementacji faktur")
    void debtCollectionWithStub() {
        Invoice overdue = new Invoice(new InvoiceId("FV/2026/7"), "Z7", new BigDecimal("50.00"),
                LocalDate.of(2026, 1, 2), LocalDate.of(2026, 1, 16), false);
        assertEquals(List.of("Przypomnienie: FV/2026/7 na 50.00 zł, termin minął 2026-01-16"),
                debtCollectionOver(List.of(overdue)).reminders(LocalDate.of(2026, 2, 1)));
    }

    @Test
    @DisplayName("miara: klienci zależni od grubego interfejsu")
    void clientsOnFatInterfaceMeasure() {
        Pattern constructor = Pattern.compile("public (\\w+)\\((\\w+) invoices\\)");
        Set<String> found = new TreeSet<>();
        for (var file : Sources.javaFiles(variantPackage())) {
            Matcher matcher = constructor.matcher(Sources.read(file));
            if (matcher.find() && CLIENTS.contains(matcher.group(1)) && matcher.group(2).equals("InvoiceService")) {
                found.add(matcher.group(1));
            }
        }
        assertEquals(new TreeSet<>(clientsOnFatInterface()), found);
    }
}
