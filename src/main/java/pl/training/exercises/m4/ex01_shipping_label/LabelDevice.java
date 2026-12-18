package pl.training.exercises.m4.ex01_shipping_label;

/** Drukarka etykiet w magazynie. Kontrakt - nie zmieniaj. */
public interface LabelDevice {
    LabelWriter open(String shipmentId);
}
