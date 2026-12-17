package pl.training.exercises.m3.ex02_library.solution;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Oś zmian, na którą zamykamy kod: nowy typ medium to jedna nowa stała. */
enum MediaType {
    BOOK("ksiazka", 30, "0.50", "20.00"),
    AUDIOBOOK("audiobook", 21, "0.50", "20.00"),
    MAGAZINE("czasopismo", 14, "0.20", "5.00"),
    FILM("film", 7, "2.00", "30.00");

    private final String label;
    private final int loanDays;
    private final BigDecimal finePerDay;
    private final BigDecimal maxFine;

    MediaType(String label, int loanDays, String finePerDay, String maxFine) {
        this.label = label;
        this.loanDays = loanDays;
        this.finePerDay = new BigDecimal(finePerDay);
        this.maxFine = new BigDecimal(maxFine);
    }

    static MediaType of(String code) {
        for (MediaType type : values()) {
            if (type.name().equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Nieznany typ: " + code);
    }

    String label() {
        return label;
    }

    LocalDate dueDate(LocalDate borrowed) {
        return borrowed.plusDays(loanDays);
    }

    BigDecimal fineFor(long daysLate) {
        return finePerDay.multiply(BigDecimal.valueOf(daysLate)).min(maxFine);
    }
}
