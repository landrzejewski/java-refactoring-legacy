package pl.training.workshop.m4.s04_extractmethod.step2;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.workshop.m4.s04_extractmethod.Order;

/**
 * Krok 2: Split Loop, potem dwa razy Extract Method: subtotal(Order, BigDecimal) i vipSeats(Order).
 *
 * <p>Co się zmieniło: pętla liczyła dwie rzeczy naraz (subtotal i vipSeats), a obie były potrzebne
 * dalej. Metoda w Javie zwraca jedną wartość, więc IDE odmówi wydzielenia całej pętli.
 * Zamiast tablicy albo mutowalnego "holdera" rozdzielamy pętlę na dwie (Split Loop, test),
 * a każdą wydzielamy osobno (test po każdej).
 *
 * <p>Koszt: dwa przejścia po liście rzędów zamiast jednego. Przy kilku miejscach w zamówieniu to
 * nieistotne, a gdyby kiedyś miało znaczenie, mierzymy, a nie zgadujemy. Bez zmian: dokument.
 * Co zostaje: składanie tekstu nadal jest w describe (krok 3).
 */
public final class TicketSummary {
    public String describe(Order order) {
        BigDecimal base = basePrice(order);
        BigDecimal subtotal = subtotal(order, base);
        int vipSeats = vipSeats(order);

        // dokument
        StringBuilder text = new StringBuilder();
        text.append("BILETY: ").append(order.title()).append('\n');
        text.append("Format: ").append(order.format())
                .append(", start ").append(order.start()).append('\n');
        text.append("Miejsc: ").append(order.rows().size());
        if (vipSeats > 0) {
            text.append(" (w tym VIP: ").append(vipSeats).append(')');
        }
        text.append('\n');
        text.append("Razem: ").append(subtotal).append('\n');
        return text.toString();
    }

    private BigDecimal basePrice(Order order) {
        BigDecimal base;
        if (order.format().equals("IMAX")) {
            base = new BigDecimal("40.00");
        } else if (order.format().equals("3D")) {
            base = new BigDecimal("32.00");
        } else {
            base = new BigDecimal("25.00");
        }
        if (order.start().getHour() < 12) {
            base = base.subtract(new BigDecimal("5.00"));
        }
        return base;
    }

    private BigDecimal subtotal(Order order, BigDecimal base) {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (int row : order.rows()) {
            BigDecimal price = base;
            if (row >= 10) {
                price = price.add(new BigDecimal("10.00"));
            }
            subtotal = subtotal.add(price);
        }
        return subtotal.setScale(2, RoundingMode.HALF_UP);
    }

    private int vipSeats(Order order) {
        int vipSeats = 0;
        for (int row : order.rows()) {
            if (row >= 10) {
                vipSeats++;
            }
        }
        return vipSeats;
    }
}
