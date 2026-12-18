package pl.training.workshop.m8.s09_stagedrollout.step3;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.zip.CRC32;

/**
 * Krok 3: wyłącznik awaryjny (kill switch) jako trzecia wartość polityki (Change Signature).
 * <p>
 * Co się zmieniło: {@code allows} sprawdza wyłącznik jako pierwszy i od razu zwraca false, więc
 * wygrywa i z procentem, i z listą testerów. {@link #current()} ma wyłącznik nieaktywny.
 * Co bez zmian: koszyki, procent i normalizacja adresów.
 * <p>
 * Wyłącznik działa bez nowego wydania tylko wtedy, gdy polityka przychodzi z konfiguracji.
 * Fabryka {@code current} jest tu zastępstwem takiego źródła.
 */
public record RolloutPolicy(int percent, Set<String> allowList, boolean killSwitch) {
    public RolloutPolicy {
        if (percent < 0 || percent > 100) {
            throw new IllegalArgumentException("Procent spoza 0-100: " + percent);
        }
        // wpisy z konfiguracji normalizujemy tak samo jak adres klienta w allows
        allowList = allowList.stream().map(RolloutPolicy::normalize).collect(Collectors.toUnmodifiableSet());
    }

    /** Dotychczasowe ustawienia produkcyjne: 0% ruchu + testerzy, wyłącznik nieaktywny. */
    public static RolloutPolicy current() {
        return new RolloutPolicy(0, Set.of("anna@kino.pl", "jan@kino.pl"), false);
    }

    public boolean allows(String email) {
        if (killSwitch) { // pierwszeństwo przed wszystkim, także przed testerami
            return false;
        }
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
