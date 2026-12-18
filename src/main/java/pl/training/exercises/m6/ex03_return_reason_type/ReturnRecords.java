package pl.training.exercises.m6.ex03_return_reason_type;

import java.util.List;
import java.util.Map;

/**
 * Kontrakt ćwiczenia: dział zwrotów czyta zgłoszenia z wierszy bazy (kolumny {@code id} i {@code reason},
 * powód to trzyliterowy kod) i zapisuje je z powrotem. Nie zmieniaj.
 */
public interface ReturnRecords {
    /** Czy sklep pokrywa koszt odesłania towaru. */
    boolean shopPaysReturnShipping(Map<String, Object> row);

    /** Raport dla działu jakości: nagłówek {@code id;reason;label}, potem jeden wiersz na zwrot. */
    String exportCsv(List<Map<String, Object>> rows);

    /** Magazyn obejrzał towar i stwierdził uszkodzenie. Zwraca wiersz do zapisu. */
    Map<String, Object> markDamaged(Map<String, Object> row);
}
