package pl.training.exercises.m3.ex02_library.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import pl.training.exercises.m3.ex02_library.LibraryDesk;
import pl.training.exercises.m3.ex02_library.Loan;
import pl.training.exercises.m3.ex02_library.ReturnedLoan;

public class LoanService implements LibraryDesk {

    @Override
    public BigDecimal fine(Loan loan, LocalDate returned) {
        long daysLate = ChronoUnit.DAYS.between(dueDate(loan), returned);
        if (daysLate <= 0) {
            return new BigDecimal("0.00");
        }
        BigDecimal perDay;
        BigDecimal max;
        switch (loan.mediaType()) {
            case "BOOK", "AUDIOBOOK" -> {
                perDay = new BigDecimal("0.50");
                max = new BigDecimal("20.00");
            }
            case "MAGAZINE" -> {
                perDay = new BigDecimal("0.20");
                max = new BigDecimal("5.00");
            }
            case "FILM" -> {
                perDay = new BigDecimal("2.00");
                max = new BigDecimal("30.00");
            }
            default -> throw new IllegalArgumentException("Nieznany typ: " + loan.mediaType());
        }
        BigDecimal fine = perDay.multiply(BigDecimal.valueOf(daysLate));
        if (fine.compareTo(max) > 0) {
            fine = max;
        }
        return fine.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String accountingReport(List<ReturnedLoan> returns) {
        Map<String, BigDecimal> sums = new HashMap<>();
        Map<String, Integer> counts = new HashMap<>();
        BigDecimal total = BigDecimal.ZERO;
        for (ReturnedLoan r : returns) {
            BigDecimal f = fine(r.loan(), r.returned());
            if (f.signum() > 0) {
                sums.merge(r.loan().mediaType(), f, BigDecimal::add);
                counts.merge(r.loan().mediaType(), 1, Integer::sum);
                total = total.add(f);
            }
        }
        StringBuilder sb = new StringBuilder("RAPORT KAR\n");
        for (String type : List.of("BOOK", "AUDIOBOOK", "MAGAZINE", "FILM")) {
            sb.append(label(type)).append(": ")
                    .append(counts.getOrDefault(type, 0)).append(" szt., ")
                    .append(amount(sums.getOrDefault(type, BigDecimal.ZERO))).append("\n");
        }
        sb.append("RAZEM: ").append(amount(total)).append("\n");
        return sb.toString();
    }

    @Override
    public List<String> reminders(List<Loan> openLoans, LocalDate today) {
        List<String> result = new ArrayList<>();
        for (Loan loan : openLoans) {
            LocalDate due = dueDate(loan);
            String what = "'" + loan.title() + "' (" + label(loan.mediaType()) + ")";
            if (today.isAfter(due)) {
                result.add(loan.reader() + ": termin zwrotu " + what + " minal " + due
                        + ", kara na dzis " + amount(fine(loan, today)));
            } else if (today.plusDays(1).equals(due)) {
                result.add(loan.reader() + ": jutro mija termin zwrotu " + what);
            }
        }
        return result;
    }

    private LocalDate dueDate(Loan loan) {
        int days;
        switch (loan.mediaType()) {
            case "BOOK":
                days = 30;
                break;
            case "AUDIOBOOK":
                days = 21;
                break;
            case "MAGAZINE":
                days = 14;
                break;
            case "FILM":
                days = 7;
                break;
            default:
                throw new IllegalArgumentException("Nieznany typ: " + loan.mediaType());
        }
        return loan.borrowed().plusDays(days);
    }

    private String label(String type) {
        return switch (type) {
            case "BOOK" -> "ksiazka";
            case "AUDIOBOOK" -> "audiobook";
            case "MAGAZINE" -> "czasopismo";
            case "FILM" -> "film";
            default -> type;
        };
    }

    private String amount(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
