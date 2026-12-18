package pl.training.exercises.m2.ex03_invoice_due_date.solution;

import java.time.DayOfWeek;
import java.time.LocalDate;

/**
 * Reguła terminu płatności wyodrębniona z {@code InvoiceIssuer} (Extract Class). Tu trafi zapowiedziana
 * zmiana (omijanie świąt), a testy przez wystawioną fakturę nie zauważą przeniesienia.
 */
class PaymentTerms {
    private static final int CONSUMER_DAYS = 14;
    private static final int BUSINESS_DAYS = 30;

    LocalDate dueDate(LocalDate issued, boolean businessCustomer) {
        LocalDate due = issued.plusDays(businessCustomer ? BUSINESS_DAYS : CONSUMER_DAYS);
        return nextWorkingDay(due);
    }

    private static LocalDate nextWorkingDay(LocalDate day) {
        if (day.getDayOfWeek() == DayOfWeek.SATURDAY) {
            return day.plusDays(2);
        }
        if (day.getDayOfWeek() == DayOfWeek.SUNDAY) {
            return day.plusDays(1);
        }
        return day;
    }
}
