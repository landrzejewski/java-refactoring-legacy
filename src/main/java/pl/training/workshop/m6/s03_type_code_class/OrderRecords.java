package pl.training.workshop.m6.s03_type_code_class;

import java.util.List;
import java.util.Map;

/**
 * Kontrakt sceny: zaplecze sklepu czyta zamówienia z wierszy bazy (kolumny {@code id} i {@code status},
 * status to liczba) i zapisuje je z powrotem. Testy rozmawiają przez niego z każdym wariantem. Nie zmieniaj go.
 */
public interface OrderRecords {
    /** Eksport dla księgowości: nagłówek {@code id;status;label}, potem jeden wiersz na zamówienie. */
    String exportCsv(List<Map<String, Object>> rows);

    /** Odczytuje zamówienie, oznacza je jako opłacone (jeśli jest nowe) i zwraca wiersz do zapisu. */
    Map<String, Object> markPaid(Map<String, Object> row);
}
