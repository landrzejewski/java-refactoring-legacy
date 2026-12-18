package pl.training.workshop.m8.s09_stagedrollout.step1;

import java.util.Set;

/**
 * Krok 1: polityka jako wartość - Extract Class dla flagi i listy wyjątków, podawana routerowi
 * w konstruktorze.
 * <p>
 * Wydzielamy ten typ ręcznie: flaga i adresy były stałymi w kodzie, a nie parametrami metody,
 * więc automatyczne Introduce Parameter Object nic by tu nie dało. Warunek ze startu przeniósł się
 * do {@link #allows(String)} bez zmian, łącznie z dosłownym porównaniem adresu.
 * <p>
 * Konfigurację da się teraz podać z zewnątrz, przetestować i opisać w przeglądzie. Na następny
 * krok zostają etapy (procent ruchu) - boolean ma tylko dwa stany.
 */
public record RolloutPolicy(boolean enabled, Set<String> allowList) {
    public RolloutPolicy {
        allowList = Set.copyOf(allowList);
    }

    /** Dotychczasowe ustawienia produkcyjne - te same, co stała i if w starym kodzie. */
    public static RolloutPolicy current() {
        return new RolloutPolicy(false, Set.of("anna@kino.pl", "jan@kino.pl"));
    }

    public boolean allows(String email) {
        return enabled || allowList.contains(email);
    }
}
