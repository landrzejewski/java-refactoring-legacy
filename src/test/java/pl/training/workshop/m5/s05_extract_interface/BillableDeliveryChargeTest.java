package pl.training.workshop.m5.s05_extract_interface;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m5.s05_extract_interface.step3.Billable;
import pl.training.workshop.m5.s05_extract_interface.step3.DeliveryCharge;

@DisplayName("m5/s05 step3 kontrakt Billable: DeliveryCharge")
final class BillableDeliveryChargeTest extends BillableContractTest {
    @Override
    protected Billable sample() {
        return new DeliveryCharge("InPost", new BigDecimal("12.19"));
    }

    @Override
    protected BigDecimal expectedGross() {
        return new BigDecimal("14.99");
    }
}
