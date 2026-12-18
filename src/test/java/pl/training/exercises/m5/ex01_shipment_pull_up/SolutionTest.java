package pl.training.exercises.m5.ex01_shipment_pull_up;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;

import pl.training.exercises.m5.ex01_shipment_pull_up.solution.CourierShipment;
import pl.training.exercises.m5.ex01_shipment_pull_up.solution.LockerShipment;
import pl.training.exercises.m5.ex01_shipment_pull_up.solution.PickupShipment;

@DisplayName("m5/ex01 solution")
final class SolutionTest extends ShipmentContractTest {
    @Override
    protected ShipmentView courier(String trackingNumber, BigDecimal weightKg, String code) {
        return new CourierShipment(trackingNumber, weightKg, code);
    }

    @Override
    protected ShipmentView locker(String trackingNumber, BigDecimal weightKg, String code) {
        return new LockerShipment(trackingNumber, weightKg, code);
    }

    @Override
    protected ShipmentView pickup(String trackingNumber, BigDecimal weightKg, String code) {
        return new PickupShipment(trackingNumber, weightKg, code);
    }
}
