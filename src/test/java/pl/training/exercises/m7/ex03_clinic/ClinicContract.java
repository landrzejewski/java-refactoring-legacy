package pl.training.exercises.m7.ex03_clinic;

import static java.time.DayOfWeek.FRIDAY;
import static java.time.DayOfWeek.MONDAY;
import static java.time.DayOfWeek.SATURDAY;
import static java.time.DayOfWeek.THURSDAY;
import static java.time.DayOfWeek.TUESDAY;
import static java.time.DayOfWeek.WEDNESDAY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Zachowanie przychodni. Te same testy uruchamia {@link ClinicTest} na kodzie startowym i na rozwiązaniu.
 * Testy korzystają tylko z kontraktu: {@link ClinicApi}, rekordów i bramki {@link SmsGateway}, której listę
 * wysłanych wiadomości czyszczą przed każdym testem.
 */
abstract class ClinicContract {

    /** 2026-03-09 to poniedziałek. */
    private static final LocalDate MONDAY_9TH = LocalDate.of(2026, 3, 9);
    private static final LocalDate TUESDAY_10TH = LocalDate.of(2026, 3, 10);
    private static final LocalDate WEDNESDAY_11TH = LocalDate.of(2026, 3, 11);
    private static final LocalDate SATURDAY_14TH = LocalDate.of(2026, 3, 14);

    private ClinicApi clinic;

    protected abstract ClinicApi newClinic();

    @BeforeEach
    void setUp() {
        SmsGateway.SENT.clear();
        clinic = newClinic();
        clinic.addDoctor(new Doctor("D-1", "Nowak", "INTERNIST", Set.of(MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY)));
        clinic.addDoctor(new Doctor("D-2", "Wisniewska", "CARDIOLOGIST", Set.of(TUESDAY, SATURDAY)));
        clinic.addDoctor(new Doctor("D-3", "Lis", "DERMATOLOGIST", Set.of(MONDAY, SATURDAY)));
        clinic.addDoctor(new Doctor("D-4", "Zielinski", "PEDIATRICIAN", Set.of(WEDNESDAY, SATURDAY)));
        clinic.addPatient(new Patient("P-1", "Anna Kowalska", "600 100 200", true));
        clinic.addPatient(new Patient("P-2", "Jan Mazur", "+48 601-200-300", false));
        clinic.addPatient(new Patient("P-3", "Ewa Lis", "602300400", false));
        clinic.addPatient(new Patient("P-4", "Piotr Nowicki", "603-400-500", true));
    }

    private static LocalDateTime at(LocalDate date, String time) {
        return LocalDateTime.of(date, LocalTime.parse(time));
    }

    @Test
    void bookingReturnsSequentialIdsAndSendsConfirmation() {
        String first = clinic.book("P-1", "D-1", at(TUESDAY_10TH, "10:30"));
        String second = clinic.book("P-2", "D-2", at(SATURDAY_14TH, "08:00"));

        assertEquals("V-1", first);
        assertEquals("V-2", second);
        assertEquals(List.of(
                "+48600100200 Potwierdzenie: wizyta V-1 u dr Nowak 2026-03-10 10:30",
                "+48601200300 Potwierdzenie: wizyta V-2 u dr Wisniewska 2026-03-14 08:00"), SmsGateway.SENT);
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
            "P-1, +48600100200",
            "P-2, +48601200300",
            "P-3, +48602300400",
            "P-4, +48603400500"})
    void confirmationGoesToNormalizedPhoneNumber(String patientId, String phone) {
        clinic.book(patientId, "D-1", at(TUESDAY_10TH, "09:00"));

        assertEquals(phone, SmsGateway.SENT.getFirst().split(" ")[0]);
    }

    @Test
    void unknownPatientIsRejectedFirst() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> clinic.book("P-9", "D-9", at(TUESDAY_10TH, "10:00")));

        assertEquals("Nieznany pacjent: P-9", error.getMessage());
        assertEquals(List.of(), SmsGateway.SENT);
    }

    @Test
    void unknownDoctorIsRejected() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> clinic.book("P-1", "D-9", at(TUESDAY_10TH, "10:00")));

        assertEquals("Nieznany lekarz: D-9", error.getMessage());
    }

    @Test
    void doctorMustWorkThatDayBeforeHourIsChecked() {
        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> clinic.book("P-1", "D-1", at(SATURDAY_14TH, "07:00")));

        assertEquals("Lekarz nie przyjmuje w tym dniu", error.getMessage());
    }

    @ParameterizedTest(name = "{0} -> dozwolona: {1}")
    @CsvSource({
            "07:30,    false",
            "08:00,    true",
            "10:15,    false",
            "10:30:15, false",
            "15:30,    true",
            "16:00,    false"})
    void visitsStartOnFullOrHalfHourBetweenEightAndHalfPastThree(String time, boolean allowed) {
        if (allowed) {
            assertEquals("V-1", clinic.book("P-1", "D-1", at(TUESDAY_10TH, time)));
        } else {
            IllegalStateException error = assertThrows(IllegalStateException.class,
                    () -> clinic.book("P-1", "D-1", at(TUESDAY_10TH, time)));
            assertEquals("Niedozwolona godzina wizyty", error.getMessage());
        }
    }

    @Test
    void doctorCannotHaveTwoVisitsAtTheSameTime() {
        clinic.book("P-1", "D-1", at(TUESDAY_10TH, "10:00"));

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> clinic.book("P-2", "D-1", at(TUESDAY_10TH, "10:00")));

        assertEquals("Termin zajety", error.getMessage());
        assertEquals("V-2", clinic.book("P-2", "D-2", at(TUESDAY_10TH, "10:00")));
        assertEquals("V-3", clinic.book("P-2", "D-1", at(TUESDAY_10TH, "10:30")));
    }

    @Test
    void failedBookingUsesNoIdAndSendsNothing() {
        assertThrows(IllegalStateException.class, () -> clinic.book("P-1", "D-2", at(MONDAY_9TH, "10:00")));

        assertEquals(List.of(), SmsGateway.SENT);
        assertEquals("V-1", clinic.book("P-1", "D-1", at(MONDAY_9TH, "10:00")));
    }

    @Test
    void remindersGoOnlyForTomorrowInOrderOfTime() {
        clinic.book("P-1", "D-1", at(TUESDAY_10TH, "12:00"));
        clinic.book("P-3", "D-1", at(WEDNESDAY_11TH, "10:00"));
        clinic.book("P-2", "D-2", at(TUESDAY_10TH, "09:00"));
        clinic.book("P-4", "D-3", at(MONDAY_9TH, "11:00"));
        SmsGateway.SENT.clear();

        int sent = clinic.sendReminders(MONDAY_9TH);

        assertEquals(2, sent);
        assertEquals(List.of(
                "+48601200300 Przypomnienie: jutro 09:00 wizyta u dr Wisniewska",
                "+48600100200 Przypomnienie: jutro 12:00 wizyta u dr Nowak"), SmsGateway.SENT);
    }

    @Test
    void noRemindersWhenNoVisitsTomorrow() {
        clinic.book("P-1", "D-1", at(WEDNESDAY_11TH, "12:00"));
        SmsGateway.SENT.clear();

        assertEquals(0, clinic.sendReminders(MONDAY_9TH));
        assertEquals(List.of(), SmsGateway.SENT);
    }

    @Test
    void insuredPatientPaysNothing() {
        String visitId = clinic.book("P-1", "D-1", at(TUESDAY_10TH, "10:00"));

        assertEquals("Wizyta V-1: pacjent 0.00, NFZ 150.00", clinic.bill(visitId));
    }

    @ParameterizedTest(name = "{0} {1} -> {2}")
    @CsvSource({
            "D-1, 2026-03-10, 150.00",
            "D-2, 2026-03-10, 250.00",
            "D-3, 2026-03-09, 200.00",
            "D-4, 2026-03-11, 180.00",
            "D-2, 2026-03-14, 300.00",
            "D-3, 2026-03-14, 240.00",
            "D-4, 2026-03-14, 216.00"})
    void privatePatientPaysPriceListWithSaturdaySurcharge(String doctorId, LocalDate date, String price) {
        String visitId = clinic.book("P-2", doctorId, at(date, "10:00"));

        assertEquals("Wizyta V-1: pacjent " + price + ", NFZ 0.00", clinic.bill(visitId));
    }

    @Test
    void noSaturdaySurchargeForNfz() {
        String visitId = clinic.book("P-1", "D-2", at(SATURDAY_14TH, "10:00"));

        assertEquals("Wizyta V-1: pacjent 0.00, NFZ 250.00", clinic.bill(visitId));
    }

    @Test
    void unknownVisitCannotBeBilled() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> clinic.bill("V-9"));

        assertEquals("Nieznana wizyta: V-9", error.getMessage());
    }

    @Test
    void nfzReportListsInsuredVisitsOfMonthChronologically() {
        clinic.book("P-1", "D-2", at(SATURDAY_14TH, "09:00"));                 // V-1
        clinic.book("P-4", "D-1", at(TUESDAY_10TH, "11:00"));                  // V-2
        clinic.book("P-2", "D-1", at(TUESDAY_10TH, "08:00"));                  // V-3 prywatnie
        clinic.book("P-1", "D-4", at(LocalDate.of(2026, 4, 1), "10:00"));      // V-4 kwiecień
        clinic.book("P-4", "D-3", at(MONDAY_9TH, "15:30"));                    // V-5
        clinic.book("P-1", "D-1", at(LocalDate.of(2026, 3, 31), "15:30"));     // V-6 ostatni dzień miesiąca
        clinic.book("P-1", "D-2", at(TUESDAY_10TH, "08:30"));                  // V-7
        clinic.book("P-4", "D-4", at(WEDNESDAY_11TH, "12:00"));                // V-8
        clinic.book("P-1", "D-1", at(LocalDate.of(2026, 2, 27), "09:00"));     // V-9 luty

        assertEquals("""
                Rozliczenie NFZ 2026-03
                2026-03-09 V-5 DERMATOLOGIST 200.00
                2026-03-10 V-7 CARDIOLOGIST 250.00
                2026-03-10 V-2 INTERNIST 150.00
                2026-03-11 V-8 PEDIATRICIAN 180.00
                2026-03-14 V-1 CARDIOLOGIST 250.00
                2026-03-31 V-6 INTERNIST 150.00
                Razem: 1180.00
                """, clinic.nfzReport(YearMonth.of(2026, 3)));
    }

    @Test
    void nfzReportForMonthWithoutVisits() {
        clinic.book("P-2", "D-1", at(TUESDAY_10TH, "08:00"));

        assertEquals("Rozliczenie NFZ 2026-03\nRazem: 0.00\n", clinic.nfzReport(YearMonth.of(2026, 3)));
    }
}
