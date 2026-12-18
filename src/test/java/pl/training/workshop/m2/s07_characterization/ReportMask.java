package pl.training.workshop.m2.s07_characterization;

import java.util.ArrayList;
import java.util.List;

/**
 * Maskowanie zmiennych części raportu (slajd 2.7, „Powtarzalność testu”), zanim kod ma szwy:
 * <ul>
 *   <li>data uruchomienia zastąpiona napisem {@code <data>},</li>
 *   <li>wiersze klientów posortowane - kolejność iteracji {@code HashMap} nie jest gwarantowana.</li>
 * </ul>
 * Ustawienia regionalne test ustala osobno, wywołaniem {@code Locale.setDefault}.
 */
final class ReportMask {
    private ReportMask() {
    }

    static String mask(String report) {
        return sortCustomerLines(report.replaceAll("(?m)^Data: .*$", "Data: <data>"));
    }

    /** Sortuje wiersze między nagłówkiem (2 linie) a wierszem „Suma:”. */
    static String sortCustomerLines(String report) {
        List<String> lines = new ArrayList<>(report.lines().toList());
        int end = lines.indexOf(lines.stream().filter(l -> l.startsWith("Suma: ")).findFirst().orElseThrow());
        List<String> customers = new ArrayList<>(lines.subList(2, end));
        customers.sort(null);
        for (int i = 0; i < customers.size(); i++) {
            lines.set(2 + i, customers.get(i));
        }
        return String.join("\n", lines) + "\n";
    }
}
