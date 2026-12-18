package pl.training.exercises.m9.ex00_coupling_map;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Żywa dokumentacja sprzężeń (slajd 8.4): opis w kodzie, który test porównuje z tym, co naprawdę robi system.
 * Implementuje ją {@code CouplingMap} w pakiecie wariantu. W start mapa jest pusta - to Twoje zadanie.
 */
public interface CouplingDocumentation {
    /** Wszystkie znane sprzężenia między modułami. */
    List<Coupling> couplings();

    /** Właściciel każdej tabeli, np. {@code "orders" -> "orders"}. */
    Map<String, String> tableOwners();

    /** Macierz dostępu do tabel: wpisy {@code "<moduł> reads|writes <tabela>"}. */
    Set<String> tableAccess();
}
