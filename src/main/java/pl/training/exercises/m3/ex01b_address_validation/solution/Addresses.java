package pl.training.exercises.m3.ex01b_address_validation.solution;

import java.util.List;

import pl.training.exercises.m3.ex01b_address_validation.Address;
import pl.training.exercises.m3.ex01b_address_validation.AddressChecks;

/** Rozwiązanie: każde zastosowanie ma własne reguły i własnego właściciela. */
public final class Addresses implements AddressChecks {
    private final ShippingAddressRules shipping = new ShippingAddressRules();
    private final InvoiceAddressRules invoice = new InvoiceAddressRules();

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Addresses() {
    }

    @Override
    public List<String> shippingErrors(Address address) {
        return shipping.errors(address);
    }

    @Override
    public List<String> consumerInvoiceErrors(Address address) {
        return invoice.consumerErrors(address);
    }

    @Override
    public List<String> companyInvoiceErrors(Address address) {
        return invoice.companyErrors(address);
    }
}
