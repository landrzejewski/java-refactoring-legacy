package pl.training.exercises.m6.ex10_carrier_adapter;

/** Paczka w API DPD. */
public record DpdParcel(String reference, double weightKg, String zip) {
}
