package pl.training.workshop.m5.s05_extract_interface;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m5.s05_extract_interface.step3.Billable;
import pl.training.workshop.m5.s05_extract_interface.step3.Product;

@DisplayName("m5/s05 step3 kontrakt Billable: Product")
final class BillableProductTest extends BillableContractTest {
    @Override
    protected Billable sample() {
        return new Product("ZK-1", "Zakładka do książki", new BigDecimal("0.50"), VatRate.SUPER_REDUCED);
    }

    @Override
    protected BigDecimal expectedGross() {
        return new BigDecimal("0.53");
    }
}
