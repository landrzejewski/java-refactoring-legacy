package pl.training.support;

import static org.junit.jupiter.api.Assertions.fail;

import java.util.Collection;
import java.util.Set;
import java.util.TreeSet;

/**
 * Zapadka (ratchet) dla bramek jakości w starym kodzie (slajd 8.5).
 *
 * <p>Stan bazowy (baseline) to lista znanych naruszeń. Bramka blokuje:
 * <ul>
 *   <li>każde nowe naruszenie spoza listy,</li>
 *   <li>każdy wpis listy, którego już nie ma w kodzie - naprawione naruszenie trzeba usunąć z listy,
 *       inaczej lista przestaje maleć i wraca miejsce na nowe naruszenia.</li>
 * </ul>
 */
public final class Ratchet {
    private Ratchet() {
    }

    public static void check(Collection<String> actual, Collection<String> baseline) {
        var added = new TreeSet<>(actual);
        added.removeAll(baseline);
        var fixed = new TreeSet<>(baseline);
        fixed.removeAll(actual);
        if (!added.isEmpty() || !fixed.isEmpty()) {
            fail(message(added, fixed));
        }
    }

    private static String message(Set<String> added, Set<String> fixed) {
        var out = new StringBuilder();
        if (!added.isEmpty()) {
            out.append("Nowe naruszenia (nie ma ich w stanie bazowym):\n");
            added.forEach(item -> out.append("  + ").append(item).append('\n'));
        }
        if (!fixed.isEmpty()) {
            out.append("Naruszenia już naprawione - usuń je ze stanu bazowego, żeby zapadka zadziałała:\n");
            fixed.forEach(item -> out.append("  - ").append(item).append('\n'));
        }
        return out.toString();
    }
}
