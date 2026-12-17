package pl.training.exercises.m4.ex03_restaurant;

import java.time.LocalDateTime;
import java.util.List;

/** Punkt wejścia ćwiczenia - część kontraktu. Testy wywołują tylko te metody. */
public interface ReservationBook {

    /** @throws IllegalArgumentException gdy stolik o tym numerze już istnieje */
    void addTable(int number, int seats, boolean outdoor);

    /** Numery stolików, które można zarezerwować dla tylu osób na tę godzinę, w kolejności dodania stolików. */
    List<Integer> freeTables(int people, LocalDateTime start);

    /**
     * @return rezerwacja z kolejnym numerem: "R1", "R2", ...
     * @throws IllegalArgumentException gdy brak nazwiska gościa albo stolika o tym numerze
     * @throws IllegalStateException    gdy stolika nie można zarezerwować
     */
    Reservation reserve(int tableNumber, String guest, int people, LocalDateTime start);

    /** @throws IllegalArgumentException gdy rezerwacja jest nieznana */
    void cancel(String reservationId);

    /**
     * Rezerwacje stolika w kolejności przyjęcia.
     *
     * @throws IllegalArgumentException gdy nie ma stolika o tym numerze
     */
    List<Reservation> reservations(int tableNumber);
}
