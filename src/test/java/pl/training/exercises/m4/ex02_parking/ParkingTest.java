package pl.training.exercises.m4.ex02_parking;

import org.junit.jupiter.api.Nested;

/**
 * Uruchom tę klasę: grupa Start sprawdza Twój kod, grupa Solution - rozwiązanie wzorcowe.
 * Publiczny konstruktor {@code ParkingLot} z ośmioma parametrami jest częścią kontraktu: zostaw go bez zmian.
 */
class ParkingTest {

    @Nested
    class Start extends ParkingContract {
        @Override
        protected ParkingDesk newParkingForThreeCars() {
            return new pl.training.exercises.m4.ex02_parking.start.ParkingLot("Parking Centrum",
                    "ul. Dluga 5", "00-001", "Warszawa",
                    "Miejskie Parkingi sp. z o.o.", "525-000-11-22", "22 555 01 02", 3);
        }
    }

    @Nested
    class Solution extends ParkingContract {
        @Override
        protected ParkingDesk newParkingForThreeCars() {
            return new pl.training.exercises.m4.ex02_parking.solution.ParkingLot("Parking Centrum",
                    "ul. Dluga 5", "00-001", "Warszawa",
                    "Miejskie Parkingi sp. z o.o.", "525-000-11-22", "22 555 01 02", 3);
        }
    }
}
