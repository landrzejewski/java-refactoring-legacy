package pl.training.workshop.m9.s04_aggregate.start;

import java.util.List;

/**
 * Sklep internetowy: druga kopia tych samych reguł, zapisana inaczej. Zajmuje miejsca w trakcie sprawdzania,
 * a gdy coś się nie uda, ręcznie je zwalnia.
 *
 * <p>Pułapka: ręczne wycofanie liczy pozycję przez {@code seats.indexOf(seat)}. Gdy klient poda to samo miejsce
 * dwa razy, wycofanie nic nie zwalnia i miejsce zostaje zajęte bez rezerwacji. Test tego nie obejmuje.
 */
final class WebShop {
    private final Screening screening;

    WebShop(Screening screening) {
        this.screening = screening;
    }

    String reserve(String id, String customer, List<String> seats) {
        for (String seat : seats) {
            boolean exists = seat.charAt(0) < 'A' + screening.getSeatsPerRow()
                    && Integer.parseInt(seat.substring(1)) <= screening.getRows();
            if (!exists) {
                // miejsca dodane przed chwilą trzeba ręcznie wycofać
                screening.getTaken().removeAll(seats.subList(0, seats.indexOf(seat)));
                return "ERROR: no such seat " + seat;
            }
            // add zajmuje miejsce już w trakcie sprawdzania
            if (!screening.getTaken().add(seat)) {
                screening.getTaken().removeAll(seats.subList(0, seats.indexOf(seat)));
                return "ERROR: seat taken " + seat;
            }
        }
        long already = screening.getReservations().stream()
                .filter(reservation -> reservation.customer().equals(customer))
                .mapToLong(reservation -> reservation.seats().size())
                .sum();
        if (already + seats.size() > 6) {
            screening.getTaken().removeAll(seats);
            return "ERROR: limit 6 seats";
        }
        screening.getReservations().add(new Reservation(id, screening, customer, seats));
        return id + " " + String.join(",", seats);
    }
}
