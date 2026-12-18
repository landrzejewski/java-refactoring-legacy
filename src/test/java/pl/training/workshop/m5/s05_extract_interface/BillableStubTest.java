package pl.training.workshop.m5.s05_extract_interface;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m5.s05_extract_interface.step3.Billable;

/** Stub testowy: implementuje tylko trzy wymagane metody, a {@code grossAmount()} dostaje z interfejsu. */
@DisplayName("m5/s05 step3 kontrakt Billable: stub testowy")
final class BillableStubTest extends BillableContractTest {
    private record PackagingFee(String name, BigDecimal netAmount, VatRate vatRate) implements Billable {
    }

    @Override
    protected Billable sample() {
        return new PackagingFee("Opakowanie prezentowe", new BigDecimal("2.00"), VatRate.REDUCED);
    }

    @Override
    protected BigDecimal expectedGross() {
        return new BigDecimal("2.16");
    }
}
