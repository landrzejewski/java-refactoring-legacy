package pl.training.exercises.m8.ex02_shipping_label.solution;

import pl.training.exercises.m8.ex02_shipping_label.AddressFormatter;
import pl.training.exercises.m8.ex02_shipping_label.Labels;
import pl.training.exercises.m8.ex02_shipping_label.Parcel;

/**
 * Rozwiązanie. Commit 1 (porządki): nazwy, StringBuilder, stała separatora, usunięty martwy kod kreskowy.
 * Commit 2 (funkcja): linia z kodem kraju pod adresem. {@link AddressFormatter} innego zespołu bez zmian.
 */
public class ShippingLabel implements Labels {
    private static final String SENDER = "NADAWCA: ShopLegacy, ul. Magazynowa 1, 00-001 Warszawa\n";
    private static final String SEPARATOR = "==============================\n";

    @Override
    public String render(Parcel parcel) {
        StringBuilder label = new StringBuilder();
        label.append(SENDER).append(SEPARATOR);
        label.append("ODBIORCA: ").append(parcel.recipient()).append("\n");
        AddressFormatter.lines(parcel.address()).forEach(line -> label.append(line).append("\n"));
        label.append("Kraj: ").append(parcel.address().countryCode()).append("\n");
        label.append(SEPARATOR);
        if (parcel.fragile()) {
            label.append("!!! OSTROZNIE !!!\n");
        }
        label.append("NR: ").append(parcel.trackingNumber()).append("\n");
        return label.toString();
    }
}
