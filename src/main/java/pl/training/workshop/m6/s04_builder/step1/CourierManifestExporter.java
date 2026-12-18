package pl.training.workshop.m6.s04_builder.step1;

import pl.training.workshop.m6.s04_builder.Manifest;
import pl.training.workshop.m6.s04_builder.ManifestExport;
import pl.training.workshop.m6.s04_builder.Parcel;

/**
 * Dokumenty XML dla kuriera budowane ręcznie z węzłów {@link TagNode} (slajd 6.4, „Ręczna budowa struktury
 * złożonej”). Wszystkie instrukcje są na jednym poziomie wcięcia, a kształt drzewa trzeba odtwarzać z nazw
 * zmiennych. Ten sam ciąg instrukcji powtarza się w trzech metodach.
 */
public class CourierManifestExporter implements ManifestExport {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CourierManifestExporter() {
    }

    @Override
    public String dispatchManifest(Manifest manifest) {
        TagNode root = new TagNode("manifest");
        root.addAttribute("id", manifest.id());
        root.addAttribute("date", manifest.date().toString());
        TagNode shipper = new TagNode("shipper");
        shipper.addAttribute("name", manifest.shipper().name());
        shipper.addAttribute("taxId", manifest.shipper().taxId());
        root.add(shipper);
        TagNode parcels = new TagNode("parcels");
        root.add(parcels);
        for (Parcel parcel : manifest.parcels()) {
            TagNode node = new TagNode("parcel");
            node.addAttribute("tracking", parcel.trackingNumber());
            node.addAttribute("weight", parcel.weightKg().toPlainString());
            node.addAttribute("cod", String.valueOf(parcel.cashOnDelivery()));
            parcels.add(node);
        }
        return root.toXml();
    }

    @Override
    public String returnManifest(Manifest manifest) {
        TagNode root = new TagNode("manifest");
        root.addAttribute("id", manifest.id());
        root.addAttribute("type", "return");
        TagNode shipper = new TagNode("shipper");
        shipper.addAttribute("name", manifest.shipper().name());
        shipper.addAttribute("taxId", manifest.shipper().taxId());
        TagNode parcels = new TagNode("parcels");
        root.add(parcels);
        for (Parcel parcel : manifest.parcels()) {
            TagNode node = new TagNode("parcel");
            node.addAttribute("tracking", parcel.trackingNumber());
            node.addAttribute("weight", parcel.weightKg().toPlainString());
            parcels.add(node);
        }
        return root.toXml();
    }

    @Override
    public String parcelLabel(Manifest manifest, Parcel parcel) {
        TagNode root = new TagNode("label");
        root.addAttribute("manifest", manifest.id());
        TagNode shipper = new TagNode("shipper");
        shipper.addAttribute("name", manifest.shipper().name());
        root.add(shipper);
        TagNode node = new TagNode("parcel");
        node.addAttribute("tracking", parcel.trackingNumber());
        node.addAttribute("weight", parcel.weightKg().toPlainString());
        node.addAttribute("cod", String.valueOf(parcel.cashOnDelivery()));
        root.add(node);
        return root.toXml();
    }
}
