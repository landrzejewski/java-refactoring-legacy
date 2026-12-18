package pl.training.workshop.m8.s09_stagedrollout.step2;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.zip.CRC32;

/**
 * Krok 2: deterministyczny podział - boolean zastąpiony procentem klientów (Change Signature).
 * <p>
 * Co się zmieniło: zamiast {@code enabled} jest {@code percent} 0-100 (dawne {@code false} to 0,
 * {@code true} to 100). Klient trafia do koszyka 0-99 ze stabilnego skrótu (CRC32)
 * znormalizowanego e-maila i dostaje nową ścieżkę, gdy jego koszyk jest mniejszy niż procent.
 * Ten sam klient zawsze dostaje tę samą ścieżkę, a zwiększenie procentu nikogo nie wyrzuca.
 * <p>
 * Świadoma zmiana zachowania: adresy są normalizowane (spacje, wielkość liter), także wpisy listy
 * testerów, a start porównywał je dosłownie. Na następny krok zostaje wyłącznik awaryjny.
 */
public record RolloutPolicy(int percent, Set<String> allowList) {
    public RolloutPolicy {
        if (percent < 0 || percent > 100) {
            throw new IllegalArgumentException("Procent spoza 0-100: " + percent);
        }
        // wpisy z konfiguracji normalizujemy tak samo jak adres klienta w allows
        allowList = allowList.stream().map(RolloutPolicy::normalize).collect(Collectors.toUnmodifiableSet());
    }

    /** Dotychczasowe ustawienia produkcyjne: 0% ruchu + testerzy. */
    public static RolloutPolicy current() {
        return new RolloutPolicy(0, Set.of("anna@kino.pl", "jan@kino.pl"));
    }

    public boolean allows(String email) {
        return allowList.contains(normalize(email)) || bucket(email) < percent;
    }

    /** Koszyk 0-99 - stabilny między restartami i maszynami (nie hashCode obiektu, nie losowanie). */
    public static int bucket(String email) {
        CRC32 crc = new CRC32();
        crc.update(normalize(email).getBytes(StandardCharsets.UTF_8));
        return (int) (crc.getValue() % 100); // getValue() >= 0, więc koszyk nigdy nie jest ujemny
    }

    private static String normalize(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
