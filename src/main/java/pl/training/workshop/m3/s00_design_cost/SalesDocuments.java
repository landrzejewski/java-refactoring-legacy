package pl.training.workshop.m3.s00_design_cost;

import java.util.List;
import java.math.BigDecimal;

/**
 * Kontrakt sceny: trzy dokumenty sklepu, które muszą liczyć VAT tak samo. Testy rozmawiają przez niego
 * z każdym wariantem (start, step1, step2). Nie zmieniaj.
 *
 * <p>Reguła: VAT liczony od każdej pozycji osobno i zaokrąglany do grosza (HALF_UP). Stawki: książki 5%,
 * żywność 8%, elektronika 23%. Litera PTU na paragonie: A = 23%, B = 8%, C = 5%.
 */
public interface SalesDocuments {
    /** Kwota brutto w koszyku. */
    BigDecimal cartTotal(List<Line> lines);

    /** Podsumowanie faktury: trzy linie „Netto”, „VAT”, „Brutto”. */
    String invoice(List<Line> lines);

    /** Linie paragonu: nazwa, liczba sztuk, kwota brutto i litera stawki PTU. */
    List<String> receipt(List<Line> lines);
}
