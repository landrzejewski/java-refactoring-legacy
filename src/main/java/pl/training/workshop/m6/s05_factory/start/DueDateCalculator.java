package pl.training.workshop.m6.s05_factory.start;

import java.time.LocalDate;

/** Termin płatności: 14 dni dla faktury, 7 dni dla pro formy. */
public class DueDateCalculator {
    public LocalDate dueDate(LocalDate issued, boolean proforma) {
        return issued.plusDays(proforma ? 7 : 14);
    }
}
