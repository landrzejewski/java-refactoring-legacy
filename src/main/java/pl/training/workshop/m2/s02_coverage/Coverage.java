package pl.training.workshop.m2.s02_coverage;

import java.util.Set;
import java.util.TreeSet;

/**
 * Miniaturowy licznik pokrycia (stabilny): pokazuje, co zlicza narzędzie w rodzaju JaCoCo.
 * Warunek ma dwie gałęzie, a linia jest pokryta już wtedy, gdy wykonano ją choć raz.
 *
 * <p>JaCoCo dopisuje takie liczniki do kodu bajtowego. Tutaj {@link TracedRefundPolicy} woła je ręcznie,
 * żeby było widać, co dokładnie się liczy. Ważne: licznik nie wie nic o asercjach. Zapisuje tylko,
 * że kod się wykonał, a nie że ktoś sprawdził jego wynik.
 */
public final class Coverage {
    private final Set<Integer> lines = new TreeSet<>();
    private final Set<String> branches = new TreeSet<>();

    void line(int number) {
        lines.add(number);
    }

    boolean branch(String condition, boolean result) {
        branches.add(condition + "=" + result); // gałąź to para (warunek, wynik): każdy if ma dwie
        return result;
    }

    public String report() {
        return "linie " + lines.size() + "/" + TracedRefundPolicy.LINES
                + ", gałęzie " + branches.size() + "/" + TracedRefundPolicy.BRANCHES;
    }
}
