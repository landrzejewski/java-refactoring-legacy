package pl.training.workshop.m6.s04_builder;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.workshop.m6.s04_builder.step2.TagBuilder;
import pl.training.workshop.m6.s04_builder.step2.TagNode;

@DisplayName("m6/s04 step2")
final class Step2Test extends ManifestExportContractTest {
    @Override
    protected ManifestExport newExporter() {
        return new pl.training.workshop.m6.s04_builder.step2.CourierManifestExporter();
    }

    @Test
    @DisplayName("budowniczy: addChild i addAttribute dają to samo drzewo co ręczna budowa")
    void childAndAttributesMatchManualTree() {
        TagNode root = new TagNode("manifest");
        root.addAttribute("id", "M-17");
        TagNode shipper = new TagNode("shipper");
        shipper.addAttribute("name", "Kowalski & Syn");
        root.add(shipper);

        String built = new TagBuilder("manifest")
                .addAttribute("id", "M-17")
                .addChild("shipper")
                    .addAttribute("name", "Kowalski & Syn")
                .toXml();

        assertEquals(root.toXml(), built);
    }
}
