package pl.training.exercises.m8.ex02_shipping_label.start;

import pl.training.exercises.m8.ex02_shipping_label.AddressFormatter;
import pl.training.exercises.m8.ex02_shipping_label.Labels;
import pl.training.exercises.m8.ex02_shipping_label.Parcel;

/**
 * Start: etykieta przewozowa. Zadanie: przewoźnik zagraniczny wymaga kodu kraju odbiorcy na etykiecie
 * (linia {@code Kraj: PL} pod adresem).
 */
public class ShippingLabel implements Labels {

    @Override
    public String render(Parcel p) {
        String r = "";
        r = r + "NADAWCA: ShopLegacy, ul. Magazynowa 1, 00-001 Warszawa\n";
        r = r + "==============================\n";
        r = r + "ODBIORCA: " + p.recipient() + "\n";
        for (String l : AddressFormatter.lines(p.address())) {
            r = r + l + "\n";
        }
        r = r + "==============================\n";
        if (p.fragile() == true) {
            r = r + "!!! OSTROZNIE !!!\n";
        }
        r = r + "NR: " + p.trackingNumber() + "\n";
        return r;
    }

    // stary kod kreskowy, przewoźnik przestał go czytać w 2022
    private String legacyBarcode(String t) {
        return "*" + t.replace("-", "") + "*";
    }
}
