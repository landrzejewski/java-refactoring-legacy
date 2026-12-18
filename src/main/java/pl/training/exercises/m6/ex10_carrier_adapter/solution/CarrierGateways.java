package pl.training.exercises.m6.ex10_carrier_adapter.solution;

import pl.training.exercises.m6.ex10_carrier_adapter.Carrier;
import pl.training.exercises.m6.ex10_carrier_adapter.DpdClient;
import pl.training.exercises.m6.ex10_carrier_adapter.InPostClient;

/** Jedyne miejsce wyboru adaptera. Każda wartość inna niż DPD, także {@code null}, to InPost - jak w starym kodzie. */
final class CarrierGateways {
    private CarrierGateways() {
    }

    static CarrierGateway forCarrier(Carrier carrier, InPostClient inPost, DpdClient dpd) {
        return carrier == Carrier.DPD ? new DpdGateway(dpd) : new InPostGateway(inPost);
    }
}
