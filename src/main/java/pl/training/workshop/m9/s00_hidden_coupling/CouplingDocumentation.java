package pl.training.workshop.m9.s00_hidden_coupling;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Żywa dokumentacja sprzężeń (slajd 8.4 „Dokumentacja żywa”): opis w kodzie, który test porównuje z tym,
 * co naprawdę robi system. Implementuje ją {@code CouplingMap} w pakiecie głównym wariantu (od kroku 1).
 */
public interface CouplingDocumentation {
    /** Wszystkie znane sprzężenia między modułami. */
    List<Coupling> couplings();

    /** Właściciel każdej tabeli, np. {@code "orders" -> "orders"}. Pusta mapa: jeszcze nie ustalono. */
    Map<String, String> tableOwners();

    /** Macierz dostępu do tabel: wpisy {@code "<moduł> reads|writes <tabela>"}. Pusty zbiór: jeszcze nie spisano. */
    Set<String> tableAccess();
}
