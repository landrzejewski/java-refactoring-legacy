package pl.training.exercises.m4.ex02_parking;

import java.time.LocalDateTime;

/**
 * Punkt wejścia ćwiczenia - część kontraktu. Testy wywołują tylko te metody
 * (oraz publiczny konstruktor {@code ParkingLot}, opisany w README).
 */
public interface ParkingDesk {

    /**
     * Wjazd pojazdu.
     *
     * @param vehicleType "CAR", "MOTORCYCLE", "VAN" albo dowolny inny (stawka jak dla samochodu)
     * @return numer biletu, np. "P0001"
     * @throws IllegalStateException gdy nie ma wolnych miejsc albo pojazd już stoi na parkingu
     */
    String enter(String plate, String vehicleType, boolean electric, LocalDateTime at);

    /**
     * Wyjazd pojazdu.
     *
     * @return paragon z opłatą
     * @throws IllegalArgumentException gdy bilet jest nieznany albo czas wyjazdu jest wcześniejszy niż wjazd
     */
    String exit(String ticketNumber, LocalDateTime at);

    /** Tablica przy wjeździe: adres, wolne miejsca, kontakt. */
    String sign();
}
