package pl.training.exercises.m6.ex10_carrier_adapter;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m6/ex10 start")
final class StartTest extends ShipmentBookingContractTest {
    @Override
    protected ShipmentBooking newBooking(Carrier carrier, InPostClient inPost, DpdClient dpd) {
        return new pl.training.exercises.m6.ex10_carrier_adapter.start.ShippingService(carrier, inPost, dpd);
    }
}
