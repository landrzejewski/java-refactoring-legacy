package pl.training.exercises.m8.ex02_shipping_label;

/** Paczka do wysyłki. */
public record Parcel(String trackingNumber, String recipient, Address address, boolean fragile) {
}
