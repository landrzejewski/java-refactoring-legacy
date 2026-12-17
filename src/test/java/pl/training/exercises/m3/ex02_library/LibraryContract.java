package pl.training.exercises.m3.ex02_library;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Zachowanie obsługi wypożyczeń. Te same testy uruchamia {@link LibraryTest} na kodzie startowym i na rozwiązaniu.
 * Testy korzystają tylko z kontraktu: {@link LibraryDesk}, {@link Loan} i {@link ReturnedLoan}.
 */
abstract class LibraryContract {

    private static final LocalDate BORROWED = LocalDate.of(2026, 3, 2);

    protected abstract LibraryDesk desk();

    private static Loan loan(String title, String mediaType) {
        return new Loan("Anna Nowak", title, mediaType, BORROWED);
    }

    @ParameterizedTest(name = "{0} zwrócony {1} -> kara {2}")
    @CsvSource({
            "BOOK,      2026-03-20, 0.00",
            "BOOK,      2026-04-01, 0.00",
            "BOOK,      2026-04-02, 0.50",
            "BOOK,      2026-04-11, 5.00",
            "BOOK,      2026-05-10, 19.50",
            "BOOK,      2026-05-11, 20.00",
            "BOOK,      2026-05-12, 20.00",
            "AUDIOBOOK, 2026-03-23, 0.00",
            "AUDIOBOOK, 2026-03-24, 0.50",
            "MAGAZINE,  2026-03-16, 0.00",
            "MAGAZINE,  2026-03-17, 0.20",
            "MAGAZINE,  2026-04-09, 4.80",
            "MAGAZINE,  2026-04-11, 5.00",
            "FILM,      2026-03-09, 0.00",
            "FILM,      2026-03-10, 2.00",
            "FILM,      2026-03-23, 28.00",
            "FILM,      2026-03-25, 30.00"})
    void fineDependsOnMediaTypeDueDateAndCap(String mediaType, LocalDate returned, String expected) {
        assertEquals(new BigDecimal(expected), desk().fine(loan("Tytul", mediaType), returned));
    }

    @Test
    void unknownMediaTypeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> desk().fine(loan("Gra", "BOARD_GAME"), BORROWED));
    }

    @Test
    void accountingReportGroupsFinesByMediaTypeInFixedOrder() {
        String report = desk().accountingReport(List.of(
                new ReturnedLoan(loan("Lalka", "BOOK"), LocalDate.of(2026, 4, 11)),
                new ReturnedLoan(loan("Potop", "BOOK"), LocalDate.of(2026, 4, 1)),
                new ReturnedLoan(loan("Mis", "FILM"), LocalDate.of(2026, 3, 12)),
                new ReturnedLoan(loan("Kuchnia", "MAGAZINE"), LocalDate.of(2026, 3, 20)),
                new ReturnedLoan(loan("Faraon", "BOOK"), LocalDate.of(2026, 5, 12))));

        assertEquals("""
                RAPORT KAR
                ksiazka: 2 szt., 25.00
                audiobook: 0 szt., 0.00
                czasopismo: 1 szt., 0.80
                film: 1 szt., 6.00
                RAZEM: 31.80
                """, report);
    }

    @Test
    void emptyAccountingReportListsAllMediaTypes() {
        assertEquals("""
                RAPORT KAR
                ksiazka: 0 szt., 0.00
                audiobook: 0 szt., 0.00
                czasopismo: 0 szt., 0.00
                film: 0 szt., 0.00
                RAZEM: 0.00
                """, desk().accountingReport(List.of()));
    }

    @Test
    void remindersForOverdueLoansAndLoansDueTomorrow() {
        List<String> reminders = desk().reminders(List.of(
                new Loan("Anna Nowak", "Lalka", "BOOK", LocalDate.of(2026, 3, 2)),
                new Loan("Jan Kowal", "Mis", "FILM", LocalDate.of(2026, 3, 30)),
                new Loan("Ola Wrona", "Kuchnia", "MAGAZINE", LocalDate.of(2026, 3, 22)),
                new Loan("Ewa Lis", "Lalka", "AUDIOBOOK", LocalDate.of(2026, 3, 1)),
                new Loan("Piotr Mak", "Faraon", "BOOK", LocalDate.of(2026, 3, 8))),
                LocalDate.of(2026, 4, 5));

        assertEquals(List.of(
                "Anna Nowak: termin zwrotu 'Lalka' (ksiazka) minal 2026-04-01, kara na dzis 2.00",
                "Jan Kowal: jutro mija termin zwrotu 'Mis' (film)",
                "Ewa Lis: termin zwrotu 'Lalka' (audiobook) minal 2026-03-22, kara na dzis 7.00"), reminders);
    }

    @Test
    void noReminderOnTheDueDateItself() {
        assertEquals(List.of(), desk().reminders(List.of(loan("Mis", "FILM")), LocalDate.of(2026, 3, 9)));
    }

    @Test
    void overdueReminderShowsCappedFine() {
        assertEquals(List.of("Anna Nowak: termin zwrotu 'Kuchnia' (czasopismo) minal 2026-03-16, kara na dzis 5.00"),
                desk().reminders(List.of(loan("Kuchnia", "MAGAZINE")), LocalDate.of(2026, 6, 1)));
    }
}
