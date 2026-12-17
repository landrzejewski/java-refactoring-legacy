package pl.training.exercises.m3.ex02_library.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import pl.training.exercises.m3.ex02_library.ReturnedLoan;

/** Raport kar. Zmienia się, gdy prosi o to księgowość. */
final class AccountingReport {

    private final OverdueFines fines;

    AccountingReport(OverdueFines fines) {
        this.fines = fines;
    }

    String render(List<ReturnedLoan> returns) {
        Map<MediaType, BigDecimal> sums = new EnumMap<>(MediaType.class);
        Map<MediaType, Integer> counts = new EnumMap<>(MediaType.class);
        BigDecimal total = BigDecimal.ZERO;
        for (ReturnedLoan returned : returns) {
            BigDecimal fine = fines.fine(returned.loan(), returned.returned());
            if (fine.signum() > 0) {
                MediaType type = MediaType.of(returned.loan().mediaType());
                sums.merge(type, fine, BigDecimal::add);
                counts.merge(type, 1, Integer::sum);
                total = total.add(fine);
            }
        }
        StringBuilder report = new StringBuilder("RAPORT KAR\n");
        for (MediaType type : MediaType.values()) {
            report.append(type.label()).append(": ")
                    .append(counts.getOrDefault(type, 0)).append(" szt., ")
                    .append(amount(sums.getOrDefault(type, BigDecimal.ZERO))).append("\n");
        }
        return report.append("RAZEM: ").append(amount(total)).append("\n").toString();
    }

    private static String amount(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
