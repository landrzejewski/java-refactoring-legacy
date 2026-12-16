package pl.training.workshop.exercise.m3;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import pl.training.workshop.exercise.m3.infra.SmsGateway;

/**
 * Siatka bezpieczeństwa: utrwala zachowanie widoczne dla klientów wypożyczalni.
 * Zależy tylko od {@link RentalApplication#create()}, metod trzech paneli i {@link SmsGateway#SENT},
 * więc wnętrze (klasy, konstruktory, pakiety domeny) można dowolnie przebudowywać.
 * <p>Import niepoprawnych danych celowo nie jest utrwalony - wprowadzenie niezmienników go zmieni.
 */
final class RentalCharacterizationTest {
    private static final String START = "2026-07-01";
    private static final String FULL_STOCK =
            "rower: 3/3, rower elektryczny: 1/1, kajak: 2/2, rower w serwisie: 2";

    private RentalApplication.Panels app;

    @BeforeEach
    void setUp() {
        SmsGateway.SENT.clear();
        app = RentalApplication.create();
    }

    private String rent(String equipment, int days, boolean insured) {
        return app.counter().rent(Map.of("phone", "600100200", "equipment", equipment,
                "days", String.valueOf(days), "start", START, "insurance", insured ? "tak" : "nie"));
    }

    private String giveBack(String id, int dayOfJuly) {
        return app.counter().giveBack(id, "2026-07-%02d".formatted(dayOfJuly));
    }

    // --- cały scenariusz ---

    @Test
    void wholeScenarioStaysTheSame() {
        assertEquals("""
                201 WYPOZYCZENIE W-0001: rower, dni: 3, kwota: 380.00 (w tym kaucja 200.00)
                201 WYPOZYCZENIE W-0002: rower elektryczny, dni: 10, kwota: 1380.00 (w tym kaucja 250.00)
                201 WYPOZYCZENIE W-0003: kajak, dni: 2, kwota: 460.00 (w tym kaucja 300.00) - SMS niewyslany
                409 brak sprzetu
                400 niepoprawny telefon
                400 niepoprawna liczba dni
                400 nieznany sprzet
                rower: 2/3, rower elektryczny: 0/1, kajak: 1/2, rower w serwisie: 2
                200 ZWROT W-0001: rower, dni: 3, kwota: 200.00
                200 ZWROT W-0002: rower elektryczny, dni: 7, kwota: 589.00
                200 DOPLATA W-0003: kajak, dni: 5, kwota: 60.00
                409 juz zwrocone W-0003
                404 brak wypozyczenia W-0099
                zaimportowano W-0004
                rower: 3/3, rower elektryczny: 3/3, kajak: 2/2, rower w serwisie: 2
                KSIEGOWOSC
                Przychod brutto 1923.00, netto 1563.41
                Srednio za dzien 83.61
                SERWIS
                BIKE dni pracy: 11 - przeglad
                EBIKE dni pracy: 7 - przeglad
                KAYAK dni pracy: 5
                """, RentalApplication.run());
    }

    // --- wypożyczenie ---

    @ParameterizedTest(name = "{0}, dni: {1}, ubezpieczenie: {2} -> {4}")
    @CsvSource({
            "BIKE,   1, false, rower,              260.00, 200.00",
            "BIKE,   6, false, rower,              560.00, 200.00",
            "BIKE,   7, false, rower,              578.00, 200.00",
            "BIKE,   7, true,  rower,              513.00, 100.00",
            "EBIKE,  1, false, rower elektryczny,  620.00, 500.00",
            "EBIKE,  6, true,  rower elektryczny, 1000.00, 250.00",
            "EBIKE,  7, false, rower elektryczny, 1256.00, 500.00",
            "KAYAK,  1, true,  kajak,              235.00, 150.00",
            "KAYAK,  6, false, kajak,              780.00, 300.00",
            "KAYAK, 10, false, kajak,             1020.00, 300.00"})
    void rentalChargesPriceAndDeposit(String equipment, int days, boolean insured,
                                      String label, String total, String deposit) {
        assertEquals("201 WYPOZYCZENIE W-0001: " + label + ", dni: " + days + ", kwota: " + total
                + " (w tym kaucja " + deposit + ")", rent(equipment, days, insured));
    }

    @Test
    void missingEquipmentDaysAndInsuranceHaveDefaults() {
        assertEquals("201 WYPOZYCZENIE W-0001: rower, dni: 1, kwota: 260.00 (w tym kaucja 200.00)",
                app.counter().rent(Map.of("phone", "600100200", "start", START)));
    }

    @ParameterizedTest(name = "telefon {0}, dni {1}, sprzet {2} -> {3}")
    @CsvSource({
            ",           1, BIKE, 400 niepoprawny telefon",
            "60010020,   1, BIKE, 400 niepoprawny telefon",
            "6001002000, 1, BIKE, 400 niepoprawny telefon",
            "60010020a,  1, BIKE, 400 niepoprawny telefon",
            "600100200,  0, BIKE, 400 niepoprawna liczba dni",
            "600100200, -1, BIKE, 400 niepoprawna liczba dni",
            "600100200,  1, SUP,  400 nieznany sprzet",
            "123,        0, SUP,  400 niepoprawny telefon",
            "600100200,  0, SUP,  400 niepoprawna liczba dni"})
    void rejectedRequestLeavesNoTrace(String phone, String days, String equipment, String expected) {
        Map<String, String> request = new HashMap<>(
                Map.of("days", days, "equipment", equipment, "start", START));
        if (phone != null) {
            request.put("phone", phone);
        }

        assertEquals(expected, app.counter().rent(request));

        assertEquals(FULL_STOCK, app.warehouse().availability());
        assertEquals(List.of(), SmsGateway.SENT);
        assertEquals("404 brak wypozyczenia W-0001", giveBack("W-0001", 2));
        assertEquals("zaimportowano W-0001",
                app.manager().importFromPartner("600100206;BIKE;1;2026-07-01;60.00"));
    }

    @Test
    void lastItemCanBeRentedAgainOnlyAfterReturn() {
        rent("EBIKE", 1, false);
        assertEquals("409 brak sprzetu", rent("EBIKE", 1, false));
        assertEquals("rower: 3/3, rower elektryczny: 0/1, kajak: 2/2, rower w serwisie: 2",
                app.warehouse().availability());

        giveBack("W-0001", 2);

        assertEquals(FULL_STOCK, app.warehouse().availability());
        assertEquals("201 WYPOZYCZENIE W-0002: rower elektryczny, dni: 1, kwota: 620.00 (w tym kaucja 500.00)",
                rent("EBIKE", 1, false));
    }

    @Test
    void bikesInRepairAreNotRentable() {
        for (int i = 0; i < 3; i++) {
            rent("BIKE", 1, false);
        }
        assertEquals("409 brak sprzetu", rent("BIKE", 1, false));
        assertEquals("rower: 0/3, rower elektryczny: 1/1, kajak: 2/2, rower w serwisie: 2",
                app.warehouse().availability());
    }

    // --- SMS ---

    @Test
    void smsIsSentOnceOnRentalAndNotOnReturn() {
        rent("KAYAK", 2, false);
        giveBack("W-0001", 3);

        assertEquals(List.of("sms.operator.pl:8443 AT+CMGS=\"+48600100200\"\r"
                + "Wypozyczenie W-0001, zwrot do 2026-07-03\u001A"), SmsGateway.SENT);
    }

    @Test
    void rejectedSmsDoesNotCancelTheRental() {
        assertEquals("201 WYPOZYCZENIE W-0001: rower, dni: 1, kwota: 260.00 (w tym kaucja 200.00)"
                        + " - SMS niewyslany",
                app.counter().rent(Map.of("phone", "000100200", "start", START)));
        assertEquals(List.of(), SmsGateway.SENT);
        assertEquals("200 ZWROT W-0001: rower, dni: 1, kwota: 200.00", giveBack("W-0001", 2));
    }

    // --- zwrot ---

    /** Wypożyczenie zaczyna się 1 lipca, więc zwrot 1+n lipca oznacza n wykorzystanych dni. */
    @ParameterizedTest(name = "{0}, umowa: {1}, ubezpieczenie: {2}, zwrot: {3} lipca -> {4} {7}")
    @CsvSource({
            // w terminie: wraca sama kaucja
            "BIKE,   3, false,  4, ZWROT,   rower,             3,  200.00,  180.00",
            "EBIKE,  7, true,   8, ZWROT,   rower elektryczny, 7,  250.00,  791.00",
            // przed czasem: należność liczona od nowa za wykorzystane dni
            "BIKE,   7, false,  7, ZWROT,   rower,             6,  218.00,  360.00",
            "BIKE,  10, false,  8, ZWROT,   rower,             7,  362.00,  378.00",
            "EBIKE,  8, true,   7, ZWROT,   rower elektryczny, 6,  404.00,  750.00",
            "EBIKE, 10, false,  8, ZWROT,   rower elektryczny, 7,  824.00,  756.00",
            "KAYAK, 10, true,   3, ZWROT,   kajak,             2,  750.00,  170.00",
            "KAYAK, 10, false,  9, ZWROT,   kajak,             8,  444.00,  576.00",
            // zwrot w dniu startu liczy się jako jeden dzień
            "BIKE,   3, false,  1, ZWROT,   rower,             1,  320.00,   60.00",
            "BIKE,   1, false,  1, ZWROT,   rower,             1,  200.00,   60.00",
            // po terminie: 1.5 stawki za dzień, bez rabatu i bez ubezpieczenia
            "BIKE,   3, false,  5, ZWROT,   rower,             4,  110.00,  270.00",
            "BIKE,   3, false,  7, DOPLATA, rower,             6,   70.00,  450.00",
            "BIKE,   1, true,   3, ZWROT,   rower,             2,   10.00,  155.00",
            "EBIKE,  6, false,  9, ZWROT,   rower elektryczny, 8,  140.00, 1080.00",
            "EBIKE,  1, true,   4, DOPLATA, rower elektryczny, 3,  110.00,  485.00",
            "KAYAK,  2, false,  6, DOPLATA, kajak,             5,   60.00,  520.00"})
    void returnSettlesDepositAndCharge(String equipment, int days, boolean insured, int dayOfJuly,
                                       String title, String label, int used, String amount, String charged) {
        rent(equipment, days, insured);

        assertEquals("200 " + title + " W-0001: " + label + ", dni: " + used + ", kwota: " + amount,
                giveBack("W-0001", dayOfJuly));

        assertEquals(FULL_STOCK, app.warehouse().availability());
        assertEquals("Przychod brutto " + charged, reportLine(1).split(",")[0]);
    }

    @Test
    void secondReturnChangesNothing() {
        rent("BIKE", 3, false);
        giveBack("W-0001", 4);
        String report = app.manager().report();

        assertEquals("409 juz zwrocone W-0001", giveBack("W-0001", 9));

        assertEquals(FULL_STOCK, app.warehouse().availability());
        assertEquals(report, app.manager().report());
    }

    // --- import i numeracja ---

    @Test
    void importedRentalIsClosedAndOnlyAffectsTheReport() {
        assertEquals("zaimportowano W-0001",
                app.manager().importFromPartner("600100206;KAYAK;2;2026-07-01;123.00"));

        assertEquals("409 juz zwrocone W-0001", giveBack("W-0001", 5));
        assertEquals(FULL_STOCK, app.warehouse().availability());
        assertEquals(List.of(), SmsGateway.SENT);
        assertEquals("""
                KSIEGOWOSC
                Przychod brutto 123.00, netto 100.00
                Srednio za dzien 61.50
                SERWIS
                KAYAK dni pracy: 2
                """, app.manager().report());
    }

    @Test
    void numbersArePaddedToFourDigitsAndGrowBeyond() {
        String[] imported = new String[10_001];
        for (int i = 1; i <= 10_000; i++) {
            imported[i] = app.manager().importFromPartner("600100206;BIKE;1;2026-07-01;60.00");
        }
        assertEquals("zaimportowano W-0009", imported[9]);
        assertEquals("zaimportowano W-0010", imported[10]);
        assertEquals("zaimportowano W-0100", imported[100]);
        assertEquals("zaimportowano W-9999", imported[9_999]);
        assertEquals("zaimportowano W-10000", imported[10_000]);
    }

    // --- magazyn ---

    @Test
    void deliveryIncreasesTotalAndAvailable() {
        rent("BIKE", 1, false);
        assertEquals("rower: 4/5, rower elektryczny: 1/1, kajak: 2/2, rower w serwisie: 2",
                app.warehouse().deliver("BIKE", 2));
    }

    // --- raport ---

    @Test
    void emptyReport() {
        assertEquals("""
                KSIEGOWOSC
                Przychod brutto 0.00, netto 0.00
                Srednio za dzien 0.00
                SERWIS
                """, app.manager().report());
    }

    @Test
    void activeRentalsCountWithAgreedDaysAndWithoutDeposit() {
        rent("KAYAK", 2, false);
        rent("BIKE", 7, true);
        assertEquals("""
                KSIEGOWOSC
                Przychod brutto 573.00, netto 465.85
                Srednio za dzien 63.67
                SERWIS
                BIKE dni pracy: 7
                KAYAK dni pracy: 2
                """, app.manager().report());
    }

    @ParameterizedTest(name = "{0} po {1} dniach -> {2}")
    @CsvSource({
            "BIKE,   9, BIKE dni pracy: 9",
            "BIKE,  10, BIKE dni pracy: 10 - przeglad",
            "EBIKE,  6, EBIKE dni pracy: 6",
            "EBIKE,  7, EBIKE dni pracy: 7 - przeglad",
            "KAYAK, 13, KAYAK dni pracy: 13",
            "KAYAK, 14, KAYAK dni pracy: 14 - przeglad"})
    void serviceLimitDependsOnEquipment(String equipment, int days, String expected) {
        app.manager().importFromPartner("600100206;" + equipment + ";" + (days - 1) + ";2026-07-01;50.00");
        app.manager().importFromPartner("600100206;" + equipment + ";1;2026-07-01;50.00");
        assertEquals(expected, reportLine(4));
    }

    private String reportLine(int index) {
        return app.manager().report().split("\n")[index];
    }
}
