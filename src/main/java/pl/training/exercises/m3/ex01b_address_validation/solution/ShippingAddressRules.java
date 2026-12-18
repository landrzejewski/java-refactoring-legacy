package pl.training.exercises.m3.ex01b_address_validation.solution;

import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m3.ex01b_address_validation.Address;

/**
 * Wymagania kuriera. Zmieniają się razem z umową przewozową, niezależnie od przepisów o fakturach,
 * więc kod podobny do {@link InvoiceAddressRules} (kod pocztowy) celowo nie jest wspólny.
 */
final class ShippingAddressRules {
    private static final String HOUSE_NUMBER_AT_END = ".*\\s\\d+[A-Za-z]?(/\\d+)?";

    List<String> errors(Address address) {
        List<String> errors = new ArrayList<>();
        if (isBlank(address.street())) {
            errors.add("brak ulicy");
        } else if (!endsWithHouseNumber(address.street())) {
            errors.add("brak numeru domu");
        }
        if (isDomestic(address)) {
            if (!isPolishPostalCode(address.postalCode())) {
                errors.add("kod pocztowy w formacie NN-NNN");
            }
        } else if (isBlank(address.postalCode())) {
            errors.add("brak kodu pocztowego");
        }
        return errors;
    }

    /**
     * Ulica kończy się numerem domu po spacji: cyfry, opcjonalna litera i numer lokalu, np. 12, 12A, 12/3.
     * Wyrażenie regularne zostaje, ale ma nazwę i opis - KISS nie zakazuje regexów, tylko zagadek.
     */
    private static boolean endsWithHouseNumber(String street) {
        return street.matches(HOUSE_NUMBER_AT_END);
    }

    private static boolean isDomestic(Address address) {
        return "PL".equals(address.country());
    }

    private static boolean isPolishPostalCode(String code) {
        return code != null && code.matches("\\d{2}-\\d{3}");
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }
}
