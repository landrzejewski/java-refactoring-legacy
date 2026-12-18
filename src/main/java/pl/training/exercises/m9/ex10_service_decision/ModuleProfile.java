package pl.training.exercises.m9.ex10_service_decision;

import java.util.Set;

/**
 * Profil modułu z mapy zależności.
 *
 * @param publicOperations     liczba operacji interfejsu modułu
 * @param foreignTables        tabele innych modułów, które moduł czyta albo pisze
 * @param synchronousPartners  moduły, które moduł woła albo które wołają go synchronicznie
 */
public record ModuleProfile(String name, int publicOperations, Set<String> foreignTables,
                            Set<String> synchronousPartners) {

    /** Powiadomienia z m9/ex09 przed podziałem: wołane przez zamówienia, czytają tabele zamówień i klientów. */
    public static final ModuleProfile NOTIFICATIONS_BEFORE_SPLIT =
            new ModuleProfile("notifications", 3, Set.of("orders", "customers"), Set.of("orders"));

    /** Powiadomienia z rozwiązania m9/ex09: zdarzenia zamówień, własny dziennik, ale kontakt pobierany od klientów. */
    public static final ModuleProfile NOTIFICATIONS_AFTER_SPLIT =
            new ModuleProfile("notifications", 1, Set.of(), Set.of("customers"));

    /** Powiadomienia z własną tabelą kontaktów aktualizowaną zdarzeniami modułu klientów (tabela odczytowa). */
    public static final ModuleProfile NOTIFICATIONS_WITH_READ_MODEL =
            new ModuleProfile("notifications", 1, Set.of(), Set.of());

    /** Moduł klientów wystawiający find/save/update/delete dla każdej tabeli. */
    public static final ModuleProfile CUSTOMERS_CRUD =
            new ModuleProfile("customers", 12, Set.of(), Set.of());
}
