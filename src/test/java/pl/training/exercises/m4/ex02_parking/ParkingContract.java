package pl.training.exercises.m4.ex02_parking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Zachowanie parkingu. Te same testy uruchamia {@link ParkingTest} na kodzie startowym i na rozwiązaniu.
 * Testy korzystają tylko z kontraktu: {@link ParkingDesk} i publicznego konstruktora {@code ParkingLot}.
 */
abstract class ParkingContract {

    private static final LocalDateTime ENTRY = LocalDateTime.of(2026, 5, 4, 8, 0);

    /** Parking "Parking Centrum" z trzema miejscami (dane w {@link ParkingTest}). */
    protected abstract ParkingDesk newParkingForThreeCars();

    private ParkingDesk desk;

    @BeforeEach
    void openParking() {
        desk = newParkingForThreeCars();
    }

    private String feeFor(String type, boolean electric, long minutes) {
        String ticket = desk.enter("WX 1001", type, electric, ENTRY);
        return line(desk.exit(ticket, ENTRY.plusMinutes(minutes)), 8);
    }

    @Test
    void wholeReceipt() {
        String ticket = desk.enter("WA 12345", "CAR", false, ENTRY);

        assertEquals("""
                Parking Centrum
                ul. Dluga 5, 00-001 Warszawa
                Operator: Miejskie Parkingi sp. z o.o., NIP 525-000-11-22
                Bilet: P0001
                Pojazd: WA 12345 (CAR)
                Wjazd: 2026-05-04T08:00
                Wyjazd: 2026-05-04T10:30
                Czas postoju: 2 h 30 min
                Oplata: 15.00
                """, desk.exit(ticket, ENTRY.plusMinutes(150)));
    }

    @Test
    void receiptMarksElectricVehicle() {
        String ticket = desk.enter("KR 777AB", "VAN", true, ENTRY);

        String receipt = desk.exit(ticket, ENTRY.plusHours(26).plusMinutes(5));

        assertEquals("Pojazd: KR 777AB (VAN, elektryczny)", line(receipt, 4));
        assertEquals("Czas postoju: 26 h 5 min", line(receipt, 7));
    }

    @Test
    void wholeSign() {
        assertEquals("""
                Parking Centrum
                ul. Dluga 5, 00-001 Warszawa
                Wolne miejsca: 3 z 3
                Kontakt: Miejskie Parkingi sp. z o.o., tel. 22 555 01 02
                """, desk.sign());
    }

    @ParameterizedTest(name = "postój {0} min -> {1}")
    @CsvSource({
            "0,  Oplata: 0.00",
            "15, Oplata: 0.00",
            "16, Oplata: 5.00",
            "60, Oplata: 5.00",
            "61, Oplata: 10.00"})
    void firstQuarterIsFreeThenEveryStartedHourCounts(long minutes, String expected) {
        assertEquals(expected, feeFor("CAR", false, minutes));
    }

    @ParameterizedTest(name = "{0}, elektryczny {1}: 2 h -> {2}")
    @CsvSource({
            "CAR,        false, Oplata: 10.00",
            "OTHER,      false, Oplata: 10.00",
            "MOTORCYCLE, false, Oplata: 5.00",
            "VAN,        false, Oplata: 16.00",
            "CAR,        true,  Oplata: 5.00",
            "MOTORCYCLE, true,  Oplata: 2.50",
            "VAN,        true,  Oplata: 8.00"})
    void hourlyRateDependsOnVehicleTypeAndDrive(String type, boolean electric, String expected) {
        assertEquals(expected, feeFor(type, electric, 120));
    }

    @Test
    void electricMotorcycleHalfRateKeepsGroszy() {
        assertEquals("Oplata: 1.25", feeFor("MOTORCYCLE", true, 30));
    }

    @ParameterizedTest(name = "postój {0} min -> {1}")
    @CsvSource({
            "480,  Oplata: 40.00",
            "481,  Oplata: 40.00",
            "1439, Oplata: 40.00",
            "1440, Oplata: 40.00",
            "1441, Oplata: 45.00",
            "1500, Oplata: 45.00",
            "3480, Oplata: 120.00"})
    void eachDayCostsAtMostEightHours(long minutes, String expected) {
        assertEquals(expected, feeFor("CAR", false, minutes));
    }

    @Test
    void dailyCapUsesElectricRate() {
        assertEquals("Oplata: 11.25", feeFor("MOTORCYCLE", true, 25 * 60));
    }

    @Test
    void signShowsFreeSpaces() {
        String first = desk.enter("WA 1", "CAR", false, ENTRY);
        desk.enter("WA 2", "CAR", false, ENTRY);
        assertEquals("Wolne miejsca: 1 z 3", line(desk.sign(), 2));

        desk.exit(first, ENTRY.plusHours(1));
        assertEquals("Wolne miejsca: 2 z 3", line(desk.sign(), 2));
    }

    @Test
    void fullParkingRejectsNextVehicleUntilSomeoneLeaves() {
        String first = desk.enter("WA 1", "CAR", false, ENTRY);
        desk.enter("WA 2", "CAR", false, ENTRY);
        desk.enter("WA 3", "CAR", false, ENTRY);

        IllegalStateException full = assertThrows(IllegalStateException.class,
                () -> desk.enter("WA 4", "CAR", false, ENTRY));
        assertEquals("Brak wolnych miejsc", full.getMessage());

        desk.exit(first, ENTRY.plusHours(1));
        assertEquals("P0004", desk.enter("WA 4", "CAR", false, ENTRY.plusHours(1)));
    }

    @Test
    void sameVehicleCannotEnterTwiceButCanReturnAfterLeaving() {
        String ticket = desk.enter("WA 1", "CAR", false, ENTRY);

        IllegalStateException twice = assertThrows(IllegalStateException.class,
                () -> desk.enter("WA 1", "CAR", false, ENTRY.plusMinutes(5)));
        assertEquals("Pojazd WA 1 jest juz na parkingu", twice.getMessage());

        desk.exit(ticket, ENTRY.plusHours(1));
        assertEquals("P0002", desk.enter("WA 1", "CAR", false, ENTRY.plusHours(2)));
    }

    @Test
    void ticketNumbersAreNotReused() {
        assertEquals("P0001", desk.enter("WA 1", "CAR", false, ENTRY));
        assertEquals("P0002", desk.enter("WA 2", "CAR", false, ENTRY));
        desk.exit("P0001", ENTRY.plusHours(1));

        assertEquals("P0003", desk.enter("WA 3", "CAR", false, ENTRY));
    }

    @Test
    void unknownOrUsedTicketIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> desk.exit("P0001", ENTRY));

        String ticket = desk.enter("WA 1", "CAR", false, ENTRY);
        desk.exit(ticket, ENTRY.plusHours(1));

        IllegalArgumentException used = assertThrows(IllegalArgumentException.class,
                () -> desk.exit(ticket, ENTRY.plusHours(2)));
        assertEquals("Nieznany bilet P0001", used.getMessage());
    }

    @Test
    void exitBeforeEntryIsRejectedAndTicketStaysValid() {
        String ticket = desk.enter("WA 1", "CAR", false, ENTRY);

        IllegalArgumentException early = assertThrows(IllegalArgumentException.class,
                () -> desk.exit(ticket, ENTRY.minusMinutes(1)));
        assertEquals("Wyjazd przed wjazdem", early.getMessage());

        assertEquals("Wolne miejsca: 2 z 3", line(desk.sign(), 2));
        assertEquals("Oplata: 5.00", line(desk.exit(ticket, ENTRY.plusMinutes(20)), 8));
    }

    private static String line(String text, int index) {
        return text.split("\n")[index];
    }
}
