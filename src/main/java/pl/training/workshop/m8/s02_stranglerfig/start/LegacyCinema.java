package pl.training.workshop.m8.s02_stranglerfig.start;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import pl.training.workshop.m8.s02_stranglerfig.BookingLedger;
import pl.training.workshop.m8.s02_stranglerfig.CinemaApi;
import pl.training.workshop.shared.Money;

/**
 * Start: stary system wystawiony klientom wprost jako {@link CinemaApi}.
 * <p>
 * Co jest nie tak: obie operacje (rezerwacja i raport) żyją w tej jednej klasie, liczą w double
 * i mają magiczne liczby, a klienci tworzą {@code new LegacyCinema(ledger)} bezpośrednio.
 * Nie ma miejsca, w którym dałoby się zdecydować, kto obsłuży pojedyncze wywołanie.
 * <p>
 * Dlaczego to boli: zespół chce przepisać rezerwację, ale raport ma zostać na razie stary.
 * Dziś da się wymienić tylko całą klasę naraz, czyli zrobić wielkie przepisanie z jednym
 * momentem przełączenia. Zwróć uwagę, że obie operacje dzielą bazę {@link BookingLedger}.
 */
public final class LegacyCinema implements CinemaApi {
    private final BookingLedger ledger;

    public LegacyCinema(BookingLedger ledger) {
        this.ledger = ledger;
    }

    @Override
    public String book(String email, String title, int format, int tickets, boolean web) {
        if (tickets <= 0) {
            return "ERROR: no seats";
        }
        double p = format == 1 ? 25.00 : format == 2 ? 32.00 : 40.00; // każdy inny kod to IMAX
        double sum = p * tickets;
        if (tickets >= 10) {
            sum = sum - sum * 0.10;
        }
        double fees = web ? 2.00 * tickets : 0;
        String id = ledger.nextId();
        // format wiersza w BookingLedger jest wspólnym kontraktem z każdym, kto czyta tę bazę
        ledger.add(new BookingLedger.Booking(id, email, title, tickets,
                new Money(BigDecimal.valueOf(sum)), new Money(BigDecimal.valueOf(fees))));
        return id;
    }

    @Override
    public String report() {
        Map<String, double[]> byTitle = new TreeMap<>(); // [0] = liczba biletów, [1] = wartość
        double fees = 0;
        int count = 0;
        for (BookingLedger.Booking b : ledger.all()) {
            double[] row = byTitle.computeIfAbsent(b.title(), k -> new double[2]);
            row[0] = row[0] + b.tickets();
            row[1] = row[1] + b.ticketsValue().amount().doubleValue();
            fees = fees + b.fees().amount().doubleValue();
            count = count + b.tickets();
        }
        StringBuilder sb = new StringBuilder("RAPORT\n");
        double revenue = 0;
        for (Map.Entry<String, double[]> e : byTitle.entrySet()) {
            sb.append(e.getKey()).append(": ").append((int) e.getValue()[0]).append(" bil., ")
                    .append(String.format(Locale.ROOT, "%.2f", e.getValue()[1])).append("\n");
            revenue = revenue + e.getValue()[1];
        }
        sb.append("Biletow: ").append(count).append("\n");
        sb.append("Przychod z biletow: ").append(String.format(Locale.ROOT, "%.2f", revenue)).append("\n");
        sb.append("Oplaty rezerwacyjne: ").append(String.format(Locale.ROOT, "%.2f", fees)).append("\n");
        return sb.toString();
    }
}
