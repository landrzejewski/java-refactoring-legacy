package pl.training.exercises.m9.ex05_carrier_acl.solution;

import pl.training.exercises.m9.ex05_carrier_acl.CarrierEvent;

/**
 * Warstwa antykorupcyjna: jedyna klasa modułu wysyłki, która zna kody przewoźnika.
 * Gdy przewoźnik zmieni albo doda kod, zmienia się tylko ta klasa.
 */
final class CarrierTranslator {
    TrackingUpdate translate(CarrierEvent event) {
        return new TrackingUpdate(event.parcelRef(), statusFor(event.code()), event.date());
    }

    // kod nieznany (przewoźnik dodaje je bez uprzedzenia) traktujemy jak „w drodze” - tak działał start
    private ShipmentStatus statusFor(String code) {
        return switch (code) {
            case "PU", "TRN" -> ShipmentStatus.IN_TRANSIT;
            case "OFD" -> ShipmentStatus.OUT_FOR_DELIVERY;
            case "DLV" -> ShipmentStatus.DELIVERED;
            case "DLP" -> ShipmentStatus.IN_PARCEL_LOCKER;
            case "EXC" -> ShipmentStatus.DELIVERY_FAILED;
            case "RTS" -> ShipmentStatus.RETURNING;
            default -> ShipmentStatus.IN_TRANSIT;
        };
    }
}
