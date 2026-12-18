package pl.training.workshop.m5.s03_extract_superclass;

import java.math.BigDecimal;
import java.time.YearMonth;

/**
 * Kontrakt sceny: dokument sprzedaży widziany przez testy (faktura, nota korygująca). Implementują go klasy
 * {@code Invoice} i {@code CreditNote} każdego wariantu. Nie zmieniaj go.
 */
public interface TaxDocument {
    String number();

    /** Numer z prefiksem serii, np. {@code FV/2026/12/7} albo {@code KOR/2026/12/3}. */
    String formattedNumber();

    boolean isIssuedIn(YearMonth month);

    /** Kwota netto dokumentu, zawsze dodatnia (także dla noty korygującej). */
    BigDecimal net();
}
