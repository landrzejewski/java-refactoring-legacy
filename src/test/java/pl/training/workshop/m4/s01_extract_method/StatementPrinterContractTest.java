package pl.training.workshop.m4.s01_extract_method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;
import pl.training.support.Sources;

/**
 * Zachowanie zestawienia zaległości zapisane przed wyodrębnianiem metod (slajdy 4.1). Każdy wariant sceny
 * dziedziczy te same testy. Wydruk i audyt trafiają do jednego {@link EventLog}, więc testy widzą także
 * kolejność skutków.
 */
abstract class StatementPrinterContractTest {
    private static final List<InvoiceLine> LINES = List.of(
            new InvoiceLine("Mysz bezprzewodowa", new BigDecimal("89.90"), false),
            new InvoiceLine("Klawiatura mechaniczna", new BigDecimal("249.00"), true),
            new InvoiceLine("Monitor 27 cali", new BigDecimal("1299.00"), false));

    private final EventLog log = new EventLog();
    private final AuditLog audit = entry -> log.record("audit: " + entry);

    /** Hook wariantu: drukarka zestawień z danego kroku. */
    protected abstract StatementPrinter newPrinter(StatementOutput out);

    /** Hook wariantu: pakiet wariantu, np. {@code ...s01_extract_method.step2}. */
    protected abstract String variantPackage();

    private String print(Invoice invoice) {
        return newPrinter(text -> log.record("| " + text)).print(invoice, audit);
    }

    private static Invoice issued() {
        return new Invoice("FV/2026/0007", "Anna Nowak", "ISSUED", LINES);
    }

    @Test
    @DisplayName("wystawiona faktura: dokładny wydruk i wpis audytu w tej samej kolejności co przed zmianą")
    void printsExactStatementWithAuditInPlace() {
        assertEquals("PRINTED", print(issued()));
        assertEquals(List.of(
                "| **********************************",
                "| ***** Faktura FV/2026/0007 *****",
                "| **********************************",
                "audit: statement FV/2026/0007 outstanding 1388.90",
                "| klient: Anna Nowak",
                "|   Mysz bezprzewodowa: 89.90",
                "|   Monitor 27 cali: 1299.00",
                "| do zapłaty: 1388.90"), log.events());
    }

    /**
     * Łapie przekazanie akumulatora jako parametru ({@code void outstandingAmount(Invoice, BigDecimal outstanding)}):
     * Java przekazuje kopię referencji, więc przypisanie w nowej metodzie nie zmienia zmiennej wywołującego.
     */
    @Test
    @DisplayName("suma zaległości to suma nieopłaconych pozycji - zmienna modyfikowana we fragmencie wraca jako wynik")
    void outstandingIsSumOfUnpaidLines() {
        print(issued());
        assertEquals(List.of("audit: statement FV/2026/0007 outstanding 1388.90"), log.eventsStartingWith("audit"));
        assertTrue(log.events().contains("| do zapłaty: 1388.90"));
    }

    /** Łapie zgubione {@code continue}: pozycja opłacona nie trafia ani do sumy, ani do szczegółów. */
    @Test
    @DisplayName("opłacone pozycje są pominięte w szczegółach")
    void paidLinesAreSkipped() {
        print(issued());
        assertFalse(log.events().stream().anyMatch(event -> event.contains("Klawiatura")));
    }

    @Test
    @DisplayName("faktura w całości opłacona: zero do zapłaty i brak pozycji")
    void fullyPaidInvoiceShowsZero() {
        Invoice paid = new Invoice("FV/2026/0008", "Jan Kowalski", "ISSUED",
                List.of(new InvoiceLine("Ładowarka", new BigDecimal("59.00"), true)));
        print(paid);
        assertEquals(List.of("| klient: Jan Kowalski", "| do zapłaty: 0"),
                log.events().subList(4, log.events().size()));
    }

    /**
     * Łapie blok z {@code return "CANCELLED"} przeniesiony w całości do metody {@code void}: {@code return}
     * kończy wtedy tylko nową metodę, a {@code print} idzie dalej - do audytu i szczegółów.
     */
    @Test
    @DisplayName("anulowana faktura: wynik CANCELLED, znacznik po nagłówku i BRAK wpisu audytu")
    void cancelledInvoiceIsNotAudited() {
        Invoice cancelled = new Invoice("FV/2026/0009", "Anna Nowak", "CANCELLED", LINES);
        assertEquals("CANCELLED", print(cancelled));
        assertEquals(0, log.count("audit"));
        assertEquals("| *** ANULOWANA ***", log.events().getLast());
        assertEquals(4, log.events().size());
    }

    @Test
    @DisplayName("storno (VOID) traktujemy jak anulowaną fakturę")
    void voidInvoiceIsTreatedAsCancelled() {
        Invoice voided = new Invoice("FV/2026/0010", "Anna Nowak", "VOID", LINES);
        assertEquals("CANCELLED", print(voided));
        assertEquals(0, log.count("audit"));
    }

    /** Łapie przesunięcie audytu za szczegóły (np. żeby „wyrównać” granice wyodrębnianego fragmentu). */
    @Test
    @DisplayName("audyt stoi między nagłówkiem a szczegółami")
    void auditIsRecordedBetweenBannerAndDetails() {
        print(issued());
        List<String> events = log.events();
        int audit = events.indexOf("audit: statement FV/2026/0007 outstanding 1388.90");
        assertTrue(audit > events.indexOf("| ***** Faktura FV/2026/0007 *****"));
        assertTrue(audit < events.indexOf("| klient: Anna Nowak"));
    }

    /** Slajd 4.1, mechanika: metodę nieprywatną mogłaby nadpisać podklasa. Sprawdzamy źródło wariantu. */
    @Test
    @DisplayName("wyodrębnione metody są prywatne - publiczny zostaje tylko print")
    void extractedMethodsArePrivate() {
        Path file = Sources.dirOf(variantPackage()).resolve("InvoiceStatementPrinter.java");
        Matcher method = Pattern.compile("(?m)^    (public |protected |private |)(static )?[\\w<>]+ (\\w+)\\(")
                .matcher(Sources.read(file));
        while (method.find()) {
            String name = method.group(3);
            if (!name.equals("print") && !name.equals("InvoiceStatementPrinter")) {
                assertEquals("private ", method.group(1), "metoda " + name + " powinna być prywatna");
            }
        }
    }
}
