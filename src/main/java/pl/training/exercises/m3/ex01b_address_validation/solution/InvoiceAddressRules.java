package pl.training.exercises.m3.ex01b_address_validation.solution;

import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m3.ex01b_address_validation.Address;

/** Przepisy o fakturach. Faktura firmowa to faktura konsumencka plus numer podatkowy. */
final class InvoiceAddressRules {

    List<String> consumerErrors(Address address) {
        List<String> errors = new ArrayList<>();
        if (isBlank(address.street())) {
            errors.add("brak ulicy");
        }
        if (isDomestic(address) && !isPolishPostalCode(address.postalCode())) {
            errors.add("kod pocztowy w formacie NN-NNN");
        }
        if (isBlank(address.city())) {
            errors.add("brak miasta");
        }
        return errors;
    }

    List<String> companyErrors(Address address) {
        List<String> errors = consumerErrors(address);
        String taxId = address.taxId();
        if (taxId == null) {
            errors.add("brak numeru podatkowego");
        } else if (isDomestic(address) && !taxId.matches("\\d{10}")) {
            errors.add("NIP: 10 cyfr");
        } else if (!isDomestic(address) && !taxId.matches("[A-Z]{2}[0-9A-Z]{2,12}")) {
            errors.add("VAT UE: 2 litery i 2-12 znaków");
        }
        return errors;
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
