package pl.training.exercises.m4.ex01_shipping_label.start;

import java.math.BigDecimal;

import pl.training.exercises.m4.ex01_shipping_label.LabelDevice;
import pl.training.exercises.m4.ex01_shipping_label.LabelPrinting;
import pl.training.exercises.m4.ex01_shipping_label.LabelWriter;
import pl.training.exercises.m4.ex01_shipping_label.Parcel;
import pl.training.exercises.m4.ex01_shipping_label.Shipment;

/**
 * Etykieta przesyłki w magazynie. Tu pracujesz. Nie zmieniaj sygnatury konstruktora - używają go testy.
 */
public class ShippingLabelPrinter implements LabelPrinting {
    private final LabelDevice device;

    public ShippingLabelPrinter(LabelDevice device) {
        this.device = device;
    }

    @Override
    public int print(Shipment shipment) {
        int printed = 0;
        LabelWriter writer = device.open(shipment.id());
        try {
            // nadawca i odbiorca
            writer.write("NADAWCA: ShopLegacy, ul. Magazynowa 1, Poznań");
            writer.write("ODBIORCA: " + shipment.recipient());
            writer.write("ADRES: " + shipment.address());

            // paczki zwykłe: linia, licznik i waga; delikatne idą niżej, na ostrzeżenia
            BigDecimal weight = BigDecimal.ZERO;
            for (Parcel parcel : shipment.parcels()) {
                if (parcel.fragile()) {
                    continue;
                }
                writer.write("PACZKA " + parcel.id() + " " + parcel.weightKg() + " kg");
                printed++;
                weight = weight.add(parcel.weightKg());
            }
            writer.write("RAZEM: " + printed + " szt., " + weight + " kg");

            // ostrzeżenia dla paczek delikatnych
            for (Parcel parcel : shipment.parcels()) {
                if (!parcel.fragile()) {
                    continue;
                }
                writer.write("!!! OSTROŻNIE: " + parcel.id());
            }
        } finally {
            writer.close();
        }
        return printed;
    }
}
