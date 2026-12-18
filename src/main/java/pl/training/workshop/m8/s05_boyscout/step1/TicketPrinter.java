package pl.training.workshop.m8.s05_boyscout.step1;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

import pl.training.workshop.m8.s05_boyscout.Ticket;
import pl.training.workshop.shared.Money;

/**
 * Krok 1 (NADUŻYCIE - antyprzykład): "skoro już tu jestem, posprzątam wszystko".
 * <p>
 * Obok dobrych ruchów (nazwy, StringBuilder, String.join) przemycono trzy zmiany zachowania:
 * sortowanie miejsc (tekstowe, więc "A10" przed "A9"), e-mail małymi literami i pominięcie linii
 * "Tel" bez telefonu. Do tego kwotę formatuje Money zamiast String.format - inna droga zaokrąglenia,
 * która w przypadkach testowych daje ten sam tekst, ale nie jest już tym samym kodem.
 * <p>
 * Każda z tych zmian może być dobrym pomysłem, ale to decyzje biznesowe, a nie sprzątanie.
 * {@code S05SolutionTest} pokazuje, które przypadki się zmieniły. Ten krok cofamy, a krok 2
 * zaczyna od start.
 */
public final class TicketPrinter {
    public String print(Ticket ticket) {
        StringBuilder text = new StringBuilder();
        text.append("Film: ").append(ticket.title()).append('\n');
        text.append("Seans: ").append(ticket.start().toLocalDate()).append(' ')
                .append(ticket.start().toLocalTime()).append('\n');
        List<String> sortedSeats = ticket.seats().stream().sorted().toList(); // zmiana zachowania
        text.append("Miejsca: ").append(String.join(", ", sortedSeats)).append('\n');
        text.append("Klient: ").append(ticket.email().trim().toLowerCase(Locale.ROOT)).append('\n'); // zmiana
        if (ticket.phone() != null) { // zmiana zachowania: bez telefonu linia znika
            text.append("Tel: ").append(ticket.phone()).append('\n');
        }
        text.append("Do zaplaty: ").append(new Money(BigDecimal.valueOf(ticket.total()))).append('\n');
        return text.toString();
    }
}
