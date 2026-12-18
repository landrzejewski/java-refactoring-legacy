package pl.training.exercises.m4.ex01_shipping_label.solution;

import java.math.BigDecimal;
import java.util.List;

import pl.training.exercises.m4.ex01_shipping_label.LabelDevice;
import pl.training.exercises.m4.ex01_shipping_label.LabelPrinting;
import pl.training.exercises.m4.ex01_shipping_label.LabelWriter;
import pl.training.exercises.m4.ex01_shipping_label.Parcel;
import pl.training.exercises.m4.ex01_shipping_label.Shipment;

/**
 * Rozwiązanie: {@code try/finally} zostało w {@code print} w całości, a wyodrębnione metody leżą w całości
 * w jego wnętrzu. Pętla z dwoma akumulatorami (licznik i waga) została podzielona: najpierw wybór paczek
 * zwykłych, potem osobno linie, liczba i suma wagi.
 */
public class ShippingLabelPrinter implements LabelPrinting {
    private final LabelDevice device;

    public ShippingLabelPrinter(LabelDevice device) {
        this.device = device;
    }

    @Override
    public int print(Shipment shipment) {
        LabelWriter writer = device.open(shipment.id());
        try {
            writeAddresses(writer, shipment);
            List<Parcel> standard = standardParcels(shipment);
            writeParcelLines(writer, standard);
            writeFragileWarnings(writer, shipment);
            return standard.size();
        } finally {
            writer.close();
        }
    }

    private void writeAddresses(LabelWriter writer, Shipment shipment) {
        writer.write("NADAWCA: ShopLegacy, ul. Magazynowa 1, Poznań");
        writer.write("ODBIORCA: " + shipment.recipient());
        writer.write("ADRES: " + shipment.address());
    }

    private List<Parcel> standardParcels(Shipment shipment) {
        return shipment.parcels().stream().filter(parcel -> !parcel.fragile()).toList();
    }

    private void writeParcelLines(LabelWriter writer, List<Parcel> standard) {
        for (Parcel parcel : standard) {
            writer.write("PACZKA " + parcel.id() + " " + parcel.weightKg() + " kg");
        }
        writer.write("RAZEM: " + standard.size() + " szt., " + totalWeight(standard) + " kg");
    }

    private BigDecimal totalWeight(List<Parcel> parcels) {
        BigDecimal weight = BigDecimal.ZERO;
        for (Parcel parcel : parcels) {
            weight = weight.add(parcel.weightKg());
        }
        return weight;
    }

    private void writeFragileWarnings(LabelWriter writer, Shipment shipment) {
        for (Parcel parcel : shipment.parcels()) {
            if (parcel.fragile()) {
                writer.write("!!! OSTROŻNIE: " + parcel.id());
            }
        }
    }
}
