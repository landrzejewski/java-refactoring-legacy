package pl.training.exercises.m6.ex15a_shipment_manifest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Wynik walidacji manifestu zapisany przed refaktoryzacją. Wspólny dla start (Twój kod) i solution. */
abstract class ManifestValidationContractTest {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-03-14T10:15:00Z"), ZoneId.of("Europe/Warsaw"));
    private static final String TODAY = "2026-03-14";

    protected abstract ManifestValidation newValidator(Clock clock);

    private String validate(Manifest manifest) {
        return newValidator(CLOCK).validate(manifest);
    }

    private static Parcel parcel(String id, String label, String weight) {
        return new Parcel(id, label, new BigDecimal(weight));
    }

    private static final List<Parcel> TWO_PARCELS = List.of(parcel("P1", "ZAM-1", "2.5"), parcel("P2", "ZAM-2", "10"));

    @Test
    @DisplayName("poprawny manifest daje VALID")
    void validManifest() {
        assertEquals("VALID", validate(new Manifest("INPOST", TWO_PARCELS, TODAY)));
    }

    /** Łapie: obcinanie zostawione w metodzie głównej albo separator z przecinkiem zamiast średnika. */
    @Test
    @DisplayName("jeden problem: bez końcowego separatora")
    void singleProblemWithoutTrailingSeparator() {
        assertEquals("INVALID: unknown carrier UPS", validate(new Manifest("UPS", TWO_PARCELS, TODAY)));
    }

    @Test
    @DisplayName("kilka problemów: dokładny tekst i kolejność przewoźnik, paczki, odbiór")
    void severalProblemsInFixedOrder() {
        assertEquals("INVALID: missing carrier; no parcels; pickup date in the past",
                validate(new Manifest(" ", List.of(), "2026-03-13")));
    }

    /** Łapie: parametr dopisujący tylko pierwszy problem paczki albo sklejający je w jeden wpis. */
    @Test
    @DisplayName("paczka z dwoma problemami: etykieta, potem waga; paczki w kolejności manifestu")
    void parcelProblemsInOrder() {
        List<Parcel> parcels = List.of(parcel("P1", "", "40"), parcel("P2", "ZAM-2", "1"), parcel("P3", null, "1"));
        assertEquals("INVALID: parcel P1: no label; parcel P1: overweight 40 kg; parcel P3: no label",
                validate(new Manifest("DPD", parcels, TODAY)));
    }

    @Test
    @DisplayName("granice: 31.5 kg i odbiór dziś są dozwolone, 31.6 kg nie")
    void boundaries() {
        assertEquals("VALID", validate(new Manifest("POCZTA", List.of(parcel("P1", "ZAM-1", "31.5")), TODAY)));
        assertEquals("INVALID: parcel P1: overweight 31.6 kg",
                validate(new Manifest("POCZTA", List.of(parcel("P1", "ZAM-1", "31.6")), TODAY)));
    }

    @Test
    @DisplayName("za dużo paczek: zgłaszane po problemach poszczególnych paczek")
    void tooManyParcelsComesAfterParcelProblems() {
        List<Parcel> parcels = new ArrayList<>(Collections.nCopies(20, parcel("P", "L", "1")));
        parcels.add(parcel("PX", "", "1"));
        assertEquals("INVALID: parcel PX: no label; too many parcels: 21", validate(new Manifest("INPOST", parcels, TODAY)));
    }

    /** Łapie: łapanie wyjątku parsowania i dopisywanie go jako problemu - to zmiana zachowania. */
    @Test
    @DisplayName("data odbioru w złym formacie: wyjątek propaguje, mimo wcześniejszych problemów")
    void malformedPickupDatePropagates() {
        assertThrows(DateTimeParseException.class, () -> validate(new Manifest(null, List.of(), "14.03.2026")));
    }

    /** Łapie: parametr zbierający jako pole walidatora - problemy jednego manifestu wyciekają do następnego. */
    @Test
    @DisplayName("ten sam walidator dla dwóch manifestów: drugi wynik nie zawiera problemów pierwszego")
    void validatorCanBeReused() {
        ManifestValidation validator = newValidator(CLOCK);
        assertThrows(DateTimeParseException.class, () -> validator.validate(new Manifest("UPS", TWO_PARCELS, "jutro")));
        assertEquals("INVALID: no parcels", validator.validate(new Manifest("DPD", List.of(), TODAY)));
        assertEquals("VALID", validator.validate(new Manifest("DPD", TWO_PARCELS, TODAY)));
    }
}
