package pl.training.workshop.m6.s04_builder;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.workshop.m6.s04_builder.step1.TagBuilder;
import pl.training.workshop.m6.s04_builder.step1.TagNode;

@DisplayName("m6/s04 step1")
final class Step1Test extends ManifestExportContractTest {
    @Override
    protected ManifestExport newExporter() {
        return new pl.training.workshop.m6.s04_builder.step1.CourierManifestExporter();
    }

    /** Slajd 6.4, mechanika, punkt 2: każdą operację budowniczego porównujemy ze starym sposobem budowy. */
    @Test
    @DisplayName("budowniczy: sam korzeń daje to samo co ręcznie utworzony węzeł")
    void rootOnlyMatchesManualTree() {
        assertEquals(new TagNode("manifest").toXml(), new TagBuilder("manifest").toXml());
    }
}
