package pl.training.exercises.m3.ex01b_address_validation;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.Sources;

/** Kontrakt ćwiczenia m3/ex01b. Wspólny dla start (Twój kod) i solution. */
abstract class AddressChecksContractTest {
    private static final Address WARSAW = new Address("Marszałkowska 12/3", "00-950", "Warszawa", "PL", null);
    private static final Address BERLIN = new Address("Unter den Linden 5", "10117", "Berlin", "DE", "DE123456789");

    protected abstract AddressChecks checks();

    protected abstract String variantPackage();

    /** Hook: czy w wariancie jest jeszcze metoda z parametrami-flagami (start: tak, cel: nie). */
    protected abstract boolean hasFlagParameters();

    @Nested
    @DisplayName("wysyłka (kurier)")
    class Shipping {
        @Test
        @DisplayName("poprawny adres krajowy i zagraniczny")
        void validAddresses() {
            assertEquals(List.of(), checks().shippingErrors(WARSAW));
            assertEquals(List.of(), checks().shippingErrors(BERLIN));
        }

        @Test
        @DisplayName("kurier wymaga numeru domu, ale nie miasta")
        void houseNumberRequiredCityNot() {
            assertEquals(List.of("brak numeru domu"),
                    checks().shippingErrors(new Address("Marszałkowska", "00-950", "", "PL", null)));
        }

        @Test
        @DisplayName("za granicą wystarczy niepusty kod pocztowy")
        void foreignPostalCode() {
            assertEquals(List.of("brak kodu pocztowego"),
                    checks().shippingErrors(new Address("Unter den Linden 5", " ", "Berlin", "DE", null)));
        }
    }

    @Nested
    @DisplayName("faktura")
    class Invoice {
        /**
         * Pułapka: reguły kuriera i reguły faktury wyglądają podobnie (ulica, kod), ale to różna wiedza.
         * Gdy wspólna metoda „uprości” warunki, faktura zacznie żądać numeru domu albo wysyłka miasta.
         */
        @Test
        @DisplayName("faktura nie wymaga numeru domu, ale wymaga miasta")
        void invoiceNeedsCityNotHouseNumber() {
            assertEquals(List.of("brak miasta"),
                    checks().consumerInvoiceErrors(new Address("Rynek", "31-001", " ", "PL", null)));
        }

        @Test
        @DisplayName("faktura zagraniczna nie sprawdza kodu pocztowego")
        void foreignInvoiceSkipsPostalCode() {
            assertEquals(List.of(), checks().consumerInvoiceErrors(new Address("Rue X 1", "", "Paryż", "FR", null)));
        }

        @Test
        @DisplayName("faktura firmowa wymaga numeru podatkowego, konsumencka nie")
        void companyNeedsTaxId() {
            assertEquals(List.of(), checks().consumerInvoiceErrors(WARSAW));
            assertEquals(List.of("brak numeru podatkowego"), checks().companyInvoiceErrors(WARSAW));
        }

        @Test
        @DisplayName("NIP krajowy: 10 cyfr; VAT UE: 2 litery i znaki")
        void taxIdFormats() {
            assertEquals(List.of("NIP: 10 cyfr"), checks().companyInvoiceErrors(
                    new Address("Rynek 1", "31-001", "Kraków", "PL", "PL5260250995")));
            assertEquals(List.of(), checks().companyInvoiceErrors(
                    new Address("Rynek 1", "31-001", "Kraków", "PL", "5260250995")));
            assertEquals(List.of(), checks().companyInvoiceErrors(BERLIN));
            assertEquals(List.of("VAT UE: 2 litery i 2-12 znaków"), checks().companyInvoiceErrors(
                    new Address("Unter den Linden 5", "10117", "Berlin", "DE", "123456789")));
        }

        @Test
        @DisplayName("błędy w ustalonej kolejności: ulica, kod, miasto, numer podatkowy")
        void errorOrder() {
            assertEquals(List.of("brak ulicy", "kod pocztowy w formacie NN-NNN", "brak miasta", "brak numeru podatkowego"),
                    checks().companyInvoiceErrors(new Address(null, "00950", null, "PL", null)));
        }
    }

    @Test
    @DisplayName("miara: metoda z parametrami-flagami boolean")
    void flagParameters() {
        boolean found = Sources.javaFiles(variantPackage()).stream().map(Sources::read)
                .anyMatch(text -> text.matches("(?s).*\\(.*boolean \\w+, boolean \\w+.*"));
        assertEquals(hasFlagParameters(), found);
    }
}
