package pl.training.exercises.m8.ex05_codemod_billing;

import java.util.ArrayList;
import java.util.List;

import pl.training.support.Sources;

/** Reguła bramki: w module pricing data tylko ze wstrzykniętego zegara. Klucz bez numeru linii. */
final class NowWithoutClockRule {
    private NowWithoutClockRule() {
    }

    static List<String> check(String file, String source) {
        List<String> result = new ArrayList<>();
        for (String line : source.lines().toList()) {
            if (line.contains("LocalDate.now()")) {
                result.add(file + " NOW_WITHOUT_CLOCK " + line.strip());
            }
        }
        return result;
    }

    static List<String> scan(String pkg) {
        List<String> result = new ArrayList<>();
        Sources.javaFiles(pkg).forEach(file -> result.addAll(check(file.getFileName().toString(), Sources.read(file))));
        return result;
    }
}
