package pl.training.workshop.m9.s06_modularmonolith.step2.reporting;

import java.time.LocalDate;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

import pl.training.workshop.m9.s06_modularmonolith.step2.repertoire.Screening;
import pl.training.workshop.m9.s06_modularmonolith.step2.repertoire.Screenings;
import pl.training.workshop.m9.s06_modularmonolith.step2.sales.BookingService;
import pl.training.workshop.m9.s06_modularmonolith.step2.sales.Formats;
import pl.training.workshop.m9.s06_modularmonolith.step2.sales.SoldTickets;

/**
 * Krok 2: raporty czytają tylko dane opublikowane przez sprzedaż ({@code soldTickets}) i repertuar
 * ({@code find}). Nie znają już statusów rezerwacji ani układu tablicy seansu.
 */
public final class ReportService {
    private final BookingService bookings;
    private final Screenings screenings;

    public ReportService(BookingService bookings, Screenings screenings) {
        this.bookings = Objects.requireNonNull(bookings, "bookings");
        this.screenings = Objects.requireNonNull(screenings, "screenings");
    }

    public String dailyReport(LocalDate day) {
        StringBuilder sb = new StringBuilder();
        sb.append("RAPORT DZIENNY ").append(day).append("\n");
        Map<String, double[]> byTitle = new TreeMap<>();
        double fees = 0;
        int tickets = 0;
        for (SoldTickets sold : bookings.soldTickets()) {
            Screening screening = screenings.find(sold.screeningId());
            if (!screening.start().toLocalDate().equals(day)) {
                continue;
            }
            double[] row = byTitle.computeIfAbsent(screening.title(), k -> new double[2]);
            row[0] = row[0] + sold.tickets();
            row[1] = row[1] + sold.ticketsSum();
            fees = fees + (sold.total() - sold.ticketsSum());
            tickets = tickets + sold.tickets();
        }
        double revenue = 0;
        for (Map.Entry<String, double[]> e : byTitle.entrySet()) {
            sb.append(e.getKey()).append(": ").append((int) e.getValue()[0])
                    .append(" bil., ").append(Formats.amount(e.getValue()[1])).append("\n");
            revenue = revenue + e.getValue()[1];
        }
        sb.append("Biletow: ").append(tickets).append("\n");
        sb.append("Przychod z biletow: ").append(Formats.amount(revenue)).append("\n");
        sb.append("Oplaty rezerwacyjne: ").append(Formats.amount(fees)).append("\n");
        sb.append("Netto (bez VAT 8%): ").append(Formats.amount(revenue / 1.08)).append("\n");
        return sb.toString();
    }

    public String settlement(String title, int week) {
        double revenue = 0;
        for (SoldTickets sold : bookings.soldTickets()) {
            if (screenings.find(sold.screeningId()).title().equals(title)) {
                revenue = revenue + sold.ticketsSum();
            }
        }
        double share;
        if (week == 1) {
            share = revenue * 0.50;
        } else if (week == 2) {
            share = revenue * 0.40;
        } else {
            share = revenue * 0.35;
        }
        if (share < 500.00) {
            share = 500.00;
        }
        return "ROZLICZENIE " + title + " tydzien " + week + ": przychod "
                + Formats.amount(revenue) + ", dla dystrybutora " + Formats.amount(share);
    }
}
