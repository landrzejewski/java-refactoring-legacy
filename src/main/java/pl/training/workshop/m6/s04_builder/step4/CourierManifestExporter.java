package pl.training.workshop.m6.s04_builder.step4;

import pl.training.workshop.m6.s04_builder.Manifest;
import pl.training.workshop.m6.s04_builder.ManifestExport;
import pl.training.workshop.m6.s04_builder.Parcel;

/**
 * Dokumenty XML dla kuriera opisane budowniczym. Klient nie tworzy węzłów i nie łączy ich sam, a wcięcia
 * w kodzie odzwierciedlają poziomy drzewa.
 */
public class CourierManifestExporter implements ManifestExport {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CourierManifestExporter() {
    }

    @Override
    public String dispatchManifest(Manifest manifest) {
        TagBuilder builder = new TagBuilder("manifest")
                .addAttribute("id", manifest.id())
                .addAttribute("date", manifest.date().toString())
                .addChild("shipper")
                    .addAttribute("name", manifest.shipper().name())
                    .addAttribute("taxId", manifest.shipper().taxId())
                .addSibling("parcels");
        for (Parcel parcel : manifest.parcels()) {
            builder.addToParent("parcels", "parcel")
                    .addAttribute("tracking", parcel.trackingNumber())
                    .addAttribute("weight", parcel.weightKg().toPlainString())
                    .addAttribute("cod", String.valueOf(parcel.cashOnDelivery()));
        }
        return builder.toXml();
    }

    @Override
    public String returnManifest(Manifest manifest) {
        // Stary kod tworzył węzeł shipper, ale nie dodawał go do drzewa. Test utrwala manifest bez nadawcy,
        // a budowniczy pokazuje to wprost. Dodanie nadawcy to zmiana zachowania: osobna decyzja i osobny test.
        TagBuilder builder = new TagBuilder("manifest")
                .addAttribute("id", manifest.id())
                .addAttribute("type", "return")
                .addChild("parcels");
        for (Parcel parcel : manifest.parcels()) {
            builder.addToParent("parcels", "parcel")
                    .addAttribute("tracking", parcel.trackingNumber())
                    .addAttribute("weight", parcel.weightKg().toPlainString());
        }
        return builder.toXml();
    }

    @Override
    public String parcelLabel(Manifest manifest, Parcel parcel) {
        return new TagBuilder("label")
                .addAttribute("manifest", manifest.id())
                .addChild("shipper")
                    .addAttribute("name", manifest.shipper().name())
                .addSibling("parcel")
                    .addAttribute("tracking", parcel.trackingNumber())
                    .addAttribute("weight", parcel.weightKg().toPlainString())
                    .addAttribute("cod", String.valueOf(parcel.cashOnDelivery()))
                .toXml();
    }
}
