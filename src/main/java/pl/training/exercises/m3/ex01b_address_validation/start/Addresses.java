package pl.training.exercises.m3.ex01b_address_validation.start;

import java.util.List;

import pl.training.exercises.m3.ex01b_address_validation.Address;
import pl.training.exercises.m3.ex01b_address_validation.AddressChecks;

/** Start: trzy różne zastosowania wołają jedną funkcję z trzema flagami. */
public final class Addresses implements AddressChecks {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Addresses() {
    }

    @Override
    public List<String> shippingErrors(Address address) {
        return AddressValidator.validate(address, !"PL".equals(address.country()), false, true);
    }

    @Override
    public List<String> consumerInvoiceErrors(Address address) {
        return AddressValidator.validate(address, !"PL".equals(address.country()), false, false);
    }

    @Override
    public List<String> companyInvoiceErrors(Address address) {
        return AddressValidator.validate(address, !"PL".equals(address.country()), true, false);
    }
}
