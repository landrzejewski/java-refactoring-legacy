package pl.training.workshop.m8.s06_expand_contract;

import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.zip.CRC32;

/**
 * Polityka wdrożenia etapowego ze slajdu 8.6, z jednym dodatkiem ze slajdu „Stabilny przydział do ścieżki”:
 * do identyfikatora użytkownika dołączana jest nazwa funkcji, żeby każdą nową funkcję nie dostawali jako
 * pierwsi ci sami użytkownicy.
 */
public record RolloutPolicy(String feature, int percent, Set<String> allowList, boolean killSwitch) {

    /** Funkcja wyłączona dla wszystkich. */
    public static RolloutPolicy off(String feature) {
        return new RolloutPolicy(feature, 0, Set.of(), false);
    }

    public boolean enabledFor(String userId) {
        if (killSwitch) {
            return false;                                // pierwszeństwo przed innymi regułami
        }
        return allowList.contains(userId) || bucket(feature, userId) < percent;
    }

    /** Stały koszyk od 0 do 99: ten sam użytkownik i funkcja zawsze dają ten sam koszyk. */
    static int bucket(String feature, String userId) {
        CRC32 crc = new CRC32();
        crc.update((feature + ":" + userId).getBytes(StandardCharsets.UTF_8));
        return (int) (crc.getValue() % 100);
    }
}
