package pl.training.exercises.m6.ex02_carrier_polymorphism.solution;

import java.time.LocalTime;

/** Planowanie nadań w magazynie. */
public class DispatchService {
    public LocalTime pickupCutoff(Carrier carrier) {
        return carrier.pickupCutoff();
    }
}
