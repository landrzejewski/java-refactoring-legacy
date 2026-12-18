package pl.training.workshop.m9.s04_aggregate.start;

import java.util.List;

/**
 * Kasa: pierwsza kopia reguł „miejsce istnieje”, „miejsce jest wolne” i „najwyżej 6 miejsc na klienta”.
 * Najpierw sprawdza wszystko, potem zmienia, ale robi to na cudzych, żywych kolekcjach seansu.
 */
final class BoxOffice {
    private final Screening screening;

    BoxOffice(Screening screening) {
        this.screening = screening;
    }

    String reserve(String id, String customer, List<String> seats) {
        for (String seat : seats) {
            if (seat.charAt(0) - 'A' >= screening.getSeatsPerRow()
                    || Integer.parseInt(seat.substring(1)) > screening.getRows()) {
                return "ERROR: no such seat " + seat;
            }
            if (screening.getTaken().contains(seat)) {
                return "ERROR: seat taken " + seat;
            }
        }
        int already = 0;
        for (Reservation reservation : screening.getReservations()) {
            if (reservation.customer().equals(customer)) {
                already += reservation.seats().size();
            }
        }
        if (already + seats.size() > 6) {
            return "ERROR: limit 6 seats";
        }
        // zmiana stanu seansu z zewnątrz: dwie kolekcje, które muszą zostać zgodne
        screening.getTaken().addAll(seats);
        screening.getReservations().add(new Reservation(id, screening, customer, seats));
        return id + " " + String.join(",", seats);
    }
}
