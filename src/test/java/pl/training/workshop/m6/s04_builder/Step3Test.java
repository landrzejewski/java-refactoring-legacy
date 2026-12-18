package pl.training.workshop.m6.s04_builder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.workshop.m6.s04_builder.step3.TagBuilder;
import pl.training.workshop.m6.s04_builder.step3.TagNode;

@DisplayName("m6/s04 step3")
final class Step3Test extends ManifestExportContractTest {
    @Override
    protected ManifestExport newExporter() {
        return new pl.training.workshop.m6.s04_builder.step3.CourierManifestExporter();
    }

    @Test
    @DisplayName("budowniczy: addSibling i addToParent dają to samo drzewo co ręczna budowa")
    void siblingAndParentMatchManualTree() {
        TagNode root = new TagNode("manifest");
        TagNode shipper = new TagNode("shipper");
        root.add(shipper);
        TagNode parcels = new TagNode("parcels");
        root.add(parcels);
        TagNode first = new TagNode("parcel");
        first.addAttribute("tracking", "P1");
        parcels.add(first);
        TagNode second = new TagNode("parcel");
        second.addAttribute("tracking", "P2");
        parcels.add(second);

        String built = new TagBuilder("manifest")
                .addChild("shipper")
                .addSibling("parcels")
                    .addChild("parcel").addAttribute("tracking", "P1")
                    .addToParent("parcels", "parcel").addAttribute("tracking", "P2")
                .toXml();

        assertEquals(root.toXml(), built);
    }

    /** Sprawdzanie w kroku: błąd pojawia się w miejscu, w którym klient go popełnił. */
    @Test
    @DisplayName("budowniczy: węzeł obok korzenia to błąd zgłaszany od razu")
    void siblingOfRootIsRejectedImmediately() {
        var error = assertThrows(IllegalStateException.class, () -> new TagBuilder("manifest").addSibling("other"));
        assertEquals("root element cannot have siblings", error.getMessage());
    }
}
