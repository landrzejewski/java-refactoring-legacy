package pl.training.exercises.m8.ex02_shipping_label;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Rozwiązanie: kontrakt porządków plus test nowej funkcji (kod kraju). */
@DisplayName("m8/ex02 solution")
final class SolutionTest extends ShippingLabelContractTest {
    @Override
    protected Labels labels() {
        return new pl.training.exercises.m8.ex02_shipping_label.solution.ShippingLabel();
    }

    @Override
    protected boolean printsCountry() {
        return true;
    }

    @Test
    @DisplayName("kod kraju jest w osobnej linii bezpośrednio pod adresem")
    void countryCodeBelowAddress() {
        Parcel czech = new Parcel("CZ-1", "Jan Novák", new Address("Dlouhá 1", "110 00", "Praha", "CZ"), false);
        assertTrue(labels().render(czech).contains("110 00 Praha\nKraj: CZ\n"));
    }
}
