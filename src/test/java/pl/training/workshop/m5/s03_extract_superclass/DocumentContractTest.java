package pl.training.workshop.m5.s03_extract_superclass;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Faktura, nota korygująca i rejestr VAT. Wspólne dla start i wszystkich kroków. Dokumenty są wołane przez typ
 * kontraktu {@link TaxDocument}, a rejestr dostaje je przez {@code record(...)}, które w kroku 4 trzyma dokument
 * w zmiennej typu {@code Document} - tam wychodzi zły wybór przeciążenia.
 */
abstract class DocumentContractTest {
    private static final YearMonth DECEMBER = YearMonth.of(2026, 12);

    /** Hook wariantu: {@code new Invoice(number, issueDate, net)}. */
    protected abstract TaxDocument newInvoice(String number, LocalDate issueDate, BigDecimal net);

    /** Hook wariantu: {@code new Invoice(series, number, issueDate, net)}. */
    protected abstract TaxDocument newInvoice(String series, String number, LocalDate issueDate, BigDecimal net);

    /** Hook wariantu: {@code new CreditNote(number, issueDate, net)}. */
    protected abstract TaxDocument newCreditNote(String number, LocalDate issueDate, BigDecimal net);

    /** Hook wariantu: {@code new VatRegister()}. */
    protected abstract VatRegisterOperations newRegister();

    private List<TaxDocument> bothKindsIssuedOn(LocalDate date) {
        return List.of(newInvoice("2026/1", date, BigDecimal.TEN), newCreditNote("2026/1", date, BigDecimal.TEN));
    }

    @Nested
    @DisplayName("numery dokumentów")
    class Numbers {
        @Test
        @DisplayName("faktura ma prefiks FV/")
        void invoiceNumberHasFvPrefix() {
            assertEquals("FV/2026/12/7", newInvoice("2026/12/7", LocalDate.of(2026, 12, 1), BigDecimal.TEN).formattedNumber());
        }

        /**
         * Łapie naiwny ruch: {@code formattedNumber} liczone w konstruktorze {@code Document}
         * ({@code this.formatted = prefix() + number}). Konstruktor bazowy działa przed przypisaniem pola
         * {@code series} w {@code Invoice}, więc wynik to {@code "null/2026/12/1"}.
         */
        @Test
        @DisplayName("faktura zaliczkowa zachowuje swoją serię FZ/")
        void advanceInvoiceKeepsItsSeries() {
            assertEquals("FZ/2026/12/1",
                    newInvoice("FZ", "2026/12/1", LocalDate.of(2026, 12, 1), BigDecimal.TEN).formattedNumber());
        }

        @Test
        @DisplayName("nota korygująca ma prefiks KOR/")
        void creditNoteNumberHasKorPrefix() {
            assertEquals("KOR/2026/12/3", newCreditNote("2026/12/3", LocalDate.of(2026, 12, 1), BigDecimal.TEN).formattedNumber());
        }
    }

    /**
     * Dwie kopie {@code isIssuedIn} w start robią to samo różnymi sposobami. Przy ujednolicaniu łatwo zgubić
     * granicę: {@code isAfter(atDay(1)) && isBefore(atEndOfMonth())} odrzuca pierwszy i ostatni dzień, a samo
     * porównanie miesięcy ({@code getMonth()}) myli lata.
     */
    @Nested
    @DisplayName("miesiąc wystawienia")
    class IssueMonth {
        @Test
        @DisplayName("pierwszy dzień miesiąca należy do miesiąca (oba rodzaje)")
        void firstDayBelongsToMonth() {
            for (TaxDocument document : bothKindsIssuedOn(LocalDate.of(2026, 12, 1))) {
                assertTrue(document.isIssuedIn(DECEMBER), document.formattedNumber());
            }
        }

        @Test
        @DisplayName("ostatni dzień miesiąca należy do miesiąca (oba rodzaje)")
        void lastDayBelongsToMonth() {
            for (TaxDocument document : bothKindsIssuedOn(LocalDate.of(2026, 12, 31))) {
                assertTrue(document.isIssuedIn(DECEMBER), document.formattedNumber());
            }
        }

        @Test
        @DisplayName("ten sam miesiąc innego roku to inny miesiąc (oba rodzaje)")
        void sameMonthOfOtherYearDoesNotBelong() {
            for (TaxDocument document : bothKindsIssuedOn(LocalDate.of(2025, 12, 15))) {
                assertFalse(document.isIssuedIn(DECEMBER), document.formattedNumber());
            }
        }
    }

    @Nested
    @DisplayName("rejestr VAT")
    class Register {
        @Test
        @DisplayName("netto miesiąca: faktury na plus, korekty na minus")
        void monthlyNetSubtractsCreditNotes() {
            VatRegisterOperations register = newRegister();
            register.record(new DocumentRow(false, "2026/12/1", LocalDate.of(2026, 12, 1), new BigDecimal("1000.00")));
            register.record(new DocumentRow(true, "2026/12/1", LocalDate.of(2026, 12, 10), new BigDecimal("100.00")));
            register.record(new DocumentRow(false, "2026/12/2", LocalDate.of(2026, 12, 31), new BigDecimal("250.00")));
            assertEquals(new BigDecimal("1150.00"), register.monthlyNet(DECEMBER));
        }

        /**
         * Łapie zły wybór przeciążenia: rejestr z {@code add(Document)} obok {@code add(CreditNote)} (np. po
         * „rozszerzeniu” parametru {@code add(Invoice)} do {@code add(Document)}). Klient trzymający notę w zmiennej
         * typu {@code Document} trafia do {@code add(Document)} i korekta liczy się na plus. Kompiluje się bez
         * ostrzeżeń, a test wołający {@code add} ze zmienną typu {@code CreditNote} nadal by przechodził.
         */
        @Test
        @DisplayName("sama korekta daje ujemne netto miesiąca")
        void creditNoteAloneGivesNegativeNet() {
            VatRegisterOperations register = newRegister();
            register.record(new DocumentRow(true, "2026/12/4", LocalDate.of(2026, 12, 15), new BigDecimal("80.00")));
            assertEquals(new BigDecimal("-80.00"), register.monthlyNet(DECEMBER));
        }

        @Test
        @DisplayName("dokumenty z innych miesięcy nie wchodzą do sumy")
        void otherMonthsAreIgnored() {
            VatRegisterOperations register = newRegister();
            register.record(new DocumentRow(false, "2026/11/9", LocalDate.of(2026, 11, 30), new BigDecimal("500.00")));
            register.record(new DocumentRow(true, "2027/1/1", LocalDate.of(2027, 1, 1), new BigDecimal("50.00")));
            register.record(new DocumentRow(false, "2026/12/5", LocalDate.of(2026, 12, 5), new BigDecimal("70.00")));
            assertEquals(new BigDecimal("70.00"), register.monthlyNet(DECEMBER));
        }
    }
}
