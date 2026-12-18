package pl.training.workshop.m5.s00a_subtyping;

import java.math.BigDecimal;
import java.util.List;

/**
 * Kontrakt sceny: dział rozliczeń, czyli klient obu typów dokumentów. Implementuje go klasa {@code Billing}
 * każdego wariantu (konstruktor {@code Billing(Mailbox)} - nie zmieniaj sygnatury).
 */
public interface BillingOperations {
    /** Wystawia fakturę sprzedaży i dopisuje ją do rejestru. */
    InvoiceOperations issue(String number, String customerEmail, List<BigDecimal> lineAmounts);

    /** Importuje fakturę archiwalną ze starego systemu. */
    ArchiveEntry importArchived(String number, int fiscalYear, List<BigDecimal> lineAmounts);

    /** Wysyła wszystkie niewysłane faktury sprzedaży i zwraca ich liczbę. Archiwum nie jest wysyłane. */
    int sendPending();

    /** Suma faktur archiwalnych z danego roku (raport dla księgowości). */
    BigDecimal archiveTotal(int fiscalYear);
}
