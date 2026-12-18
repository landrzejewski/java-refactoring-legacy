package pl.training.exercises.m6.ex02_carrier_polymorphism.start;

import java.time.LocalTime;

import pl.training.exercises.m6.ex02_carrier_polymorphism.CarrierType;

/** Planowanie nadań w magazynie. */
public class DispatchService {
    public LocalTime pickupCutoff(Carrier carrier) {
        if (carrier.getType() == CarrierType.DPD) {
            return LocalTime.of(16, 0);
        } else if (carrier.getType() == CarrierType.INPOST) {
            return LocalTime.of(18, 30);
        }
        return LocalTime.of(14, 0);
    }
}
