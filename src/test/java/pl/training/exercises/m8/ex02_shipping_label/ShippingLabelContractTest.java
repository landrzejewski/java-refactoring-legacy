package pl.training.exercises.m8.ex02_shipping_label;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.Approvals;
import pl.training.support.Sources;

/**
 * Kontrakt etykiety. Golden master różni się między start a rozwiązaniem tylko linią z kodem kraju - to
 * świadoma zmiana, więc ma osobny zatwierdzony plik. Pozostałe testy łapią „porządki”, które zmieniają
 * funkcję, i zmiany w kodzie innego zespołu.
 */
abstract class ShippingLabelContractTest {

    /** Hook: punkt wejścia {@code new ShippingLabel()}. */
    protected abstract Labels labels();

    /** Hook: czy wariant ma już nową funkcję (linię z kodem kraju). */
    protected abstract boolean printsCountry();

    protected static final Parcel PARCEL = new Parcel("PL-0042-77", "Anna Nowak-Kowalska",
            new Address("ul. Długa 5/3", "31-147", "Kraków", "PL"), true);

    @Test
    @DisplayName("etykieta zgadza się z zatwierdzonym wydrukiem")
    void labelMatchesApprovedOutput() {
        Approvals.verify(printsCountry() ? "m8-ex02-label-with-country.txt" : "m8-ex02-label.txt",
                labels().render(PARCEL));
    }

    @Test
    @DisplayName("miasto i odbiorca w oryginalnej wielkości liter - wielkie litery to zmiana wydruku, nie porządek")
    void cityAndRecipientKeepOriginalCase() {
        String label = labels().render(PARCEL);
        assertTrue(label.contains("31-147 Kraków\n"), label);
        assertTrue(label.contains("ODBIORCA: Anna Nowak-Kowalska\n"), label);
    }

    @Test
    @DisplayName("ostrzeżenie tylko dla paczek delikatnych")
    void fragileWarningOnlyWhenFragile() {
        Parcel regular = new Parcel(PARCEL.trackingNumber(), PARCEL.recipient(), PARCEL.address(), false);
        assertTrue(labels().render(PARCEL).contains("!!! OSTROZNIE !!!\n"));
        assertTrue(!labels().render(regular).contains("OSTROZNIE"));
    }

    @Test
    @DisplayName("AddressFormatter zespołu Logistyka jest nietknięty (źródło zgodne z zatwierdzonym)")
    void sharedFormatterUntouched() {
        Path source = Sources.dirOf("pl.training.exercises.m8.ex02_shipping_label").resolve("AddressFormatter.java");
        Approvals.verify("m8-ex02-address-formatter-source.txt", Sources.read(source));
    }
}
