package pl.training.exercises.m3.ex01b_address_validation.start;

import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m3.ex01b_address_validation.Address;

/**
 * Zła abstrakcja: kiedyś jedna walidacja adresu, dziś trzy zestawy przepisów (kurier, faktura konsumencka,
 * faktura firmowa) rozróżniane flagami. Każda nowa różnica to nowy parametr albo nowe {@code if}.
 */
final class AddressValidator {

    private AddressValidator() {
    }

    static List<String> validate(Address a, boolean foreign, boolean company, boolean forShipping) {
        List<String> errors = new ArrayList<>();
        if (a.street() == null || a.street().isBlank()) {
            errors.add("brak ulicy");
        } else if (forShipping && !a.street().matches(".*\\s\\d+[A-Za-z]?(/\\d+)?$")) {
            errors.add("brak numeru domu");
        }
        if (!foreign && (a.postalCode() == null || !a.postalCode().matches("\\d{2}-\\d{3}"))) {
            errors.add("kod pocztowy w formacie NN-NNN");
        } else if (foreign && forShipping && (a.postalCode() == null || a.postalCode().isBlank())) {
            errors.add("brak kodu pocztowego");
        }
        if (!forShipping && (a.city() == null || a.city().isBlank())) {
            errors.add("brak miasta");
        }
        if (company && !forShipping) {
            if (a.taxId() == null) {
                errors.add("brak numeru podatkowego");
            } else if (!foreign && !a.taxId().matches("\\d{10}")) {
                errors.add("NIP: 10 cyfr");
            } else if (foreign && !a.taxId().matches("[A-Z]{2}[0-9A-Z]{2,12}")) {
                errors.add("VAT UE: 2 litery i 2-12 znaków");
            }
        }
        return errors;
    }
}
