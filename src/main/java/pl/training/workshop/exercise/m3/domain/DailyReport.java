package pl.training.workshop.exercise.m3.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Raport dla księgowości i dla serwisu sprzętu. */
public final class DailyReport {
    public String render(List<Rental> rentals) {
        StringBuilder out = new StringBuilder();

        BigDecimal gross = new BigDecimal("0.00");
        int days = 0;
        for (Rental rental : rentals) {
            gross = gross.add(rental.getCharged());
            days += countedDays(rental);
        }
        BigDecimal net = gross.divide(new BigDecimal("1.23"), 2, RoundingMode.HALF_UP);
        out.append("KSIEGOWOSC\n");
        out.append("Przychod brutto ").append(gross).append(", netto ").append(net).append('\n');
        out.append("Srednio za dzien ").append(days == 0 ? "0.00"
                : gross.divide(BigDecimal.valueOf(days), 2, RoundingMode.HALF_UP)).append('\n');

        Map<String, Integer> usage = new TreeMap<>();
        for (Rental rental : rentals) {
            usage.merge(rental.getEquipment(), countedDays(rental), Integer::sum);
        }
        out.append("SERWIS\n");
        for (Map.Entry<String, Integer> entry : usage.entrySet()) {
            int limit = switch (entry.getKey()) {
                case "EBIKE" -> 7;
                case "KAYAK" -> 14;
                default -> 10;
            };
            out.append(entry.getKey()).append(" dni pracy: ").append(entry.getValue())
                    .append(entry.getValue() >= limit ? " - przeglad" : "").append('\n');
        }
        return out.toString();
    }

    private int countedDays(Rental rental) {
        return rental.getDays();
    }
}
