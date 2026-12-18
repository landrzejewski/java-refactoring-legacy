package pl.training.workshop.m6.s04_builder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.Sources;
import pl.training.workshop.m6.s04_builder.step4.TagBuilder;

@DisplayName("m6/s04 step4")
final class Step4Test extends ManifestExportContractTest {
    @Override
    protected ManifestExport newExporter() {
        return new pl.training.workshop.m6.s04_builder.step4.CourierManifestExporter();
    }

    /** Slajd „Moment sprawdzania danych i koszty Budowniczego”: budowniczy jest jednorazowy. */
    @Test
    @DisplayName("budowniczy po toXml() odrzuca dalsze zmiany, a zwrócony XML zostaje bez zmian")
    void builderIsSingleUse() {
        TagBuilder builder = new TagBuilder("manifest").addChild("parcels");
        String xml = builder.toXml();

        var error = assertThrows(IllegalStateException.class, () -> builder.addChild("parcel"));

        assertEquals("builder already finished", error.getMessage());
        assertEquals("<manifest><parcels/></manifest>", xml);
        assertEquals(xml, builder.toXml());
    }

    @Test
    @DisplayName("węzły tworzy tylko budowniczy: TagNode nie ma publicznego konstruktora")
    void tagNodeIsHiddenBehindBuilder() {
        String source = Sources.read(Path.of("src/main/java/pl/training/workshop/m6/s04_builder/step4/TagNode.java"));
        assertFalse(source.contains("public TagNode("));
        assertFalse(source.contains("public class TagNode"));
    }
}
