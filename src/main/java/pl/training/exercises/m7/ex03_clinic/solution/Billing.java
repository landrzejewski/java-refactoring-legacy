package pl.training.exercises.m7.ex03_clinic.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.YearMonth;

/** Rozliczenia: rachunek dla pacjenta i miesięczny raport dla NFZ. */
public class Billing {

    private static final BigDecimal SATURDAY_SURCHARGE = new BigDecimal("1.2");

    private final VisitRepository visits;

    public Billing(VisitRepository visits) {
        this.visits = visits;
    }

    public String bill(String visitId) {
        Visit visit = visits.findById(visitId)
                .orElseThrow(() -> new IllegalArgumentException("Nieznana wizyta: " + visitId));
        BigDecimal price = PriceList.priceOf(visit.doctor().specialty());
        if (visit.patient().insured()) {
            return "Wizyta " + visit.id() + ": pacjent 0.00, NFZ " + price;
        }
        if (visit.start().getDayOfWeek() == DayOfWeek.SATURDAY) {
            price = price.multiply(SATURDAY_SURCHARGE).setScale(2, RoundingMode.HALF_UP);
        }
        return "Wizyta " + visit.id() + ": pacjent " + price + ", NFZ 0.00";
    }

    public String nfzReport(YearMonth month) {
        StringBuilder report = new StringBuilder("Rozliczenie NFZ " + month + "\n");
        BigDecimal total = BigDecimal.ZERO.setScale(2);
        for (Visit visit : visits.findChronologically(
                visit -> visit.patient().insured() && YearMonth.from(visit.start()).equals(month))) {
            BigDecimal amount = PriceList.priceOf(visit.doctor().specialty());
            report.append(visit.start().toLocalDate()).append(" ").append(visit.id()).append(" ")
                    .append(visit.doctor().specialty()).append(" ").append(amount).append("\n");
            total = total.add(amount);
        }
        report.append("Razem: ").append(total).append("\n");
        return report.toString();
    }
}
