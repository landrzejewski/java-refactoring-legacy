package pl.training.workshop.m6.s04_builder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Dokładny XML dokumentów kuriera, spisany przed refaktoryzacją. Każdy wariant sceny musi dać znak w znak
 * ten sam wynik: kolejność węzłów i atrybutów, znaczniki puste i zamianę znaków specjalnych.
 */
abstract class ManifestExportContractTest {
    private static final Shipper SHIPPER = new Shipper("Kowalski & Syn", "5260001122");
    private static final Parcel P1 = new Parcel("P1", new BigDecimal("1.20"), false);
    private static final Parcel P2 = new Parcel("P2", new BigDecimal("0.5"), true);
    private static final Parcel P3 = new Parcel("P3", new BigDecimal("12.000"), false);

    /** Hook wariantu: jak utworzyć eksporter w danym kroku. */
    protected abstract ManifestExport newExporter();

    private static Manifest manifest(Parcel... parcels) {
        return new Manifest("M-17", LocalDate.of(2026, 3, 30), SHIPPER, List.of(parcels));
    }

    @Nested
    @DisplayName("manifest nadania")
    class DispatchManifest {
        @Test
        @DisplayName("bez paczek: pusty znacznik parcels")
        void withoutParcels() {
            assertEquals("<manifest id=\"M-17\" date=\"2026-03-30\">"
                    + "<shipper name=\"Kowalski &amp; Syn\" taxId=\"5260001122\"/>"
                    + "<parcels/>"
                    + "</manifest>", newExporter().dispatchManifest(manifest()));
        }

        @Test
        @DisplayName("jedna paczka")
        void withOneParcel() {
            assertEquals("<manifest id=\"M-17\" date=\"2026-03-30\">"
                    + "<shipper name=\"Kowalski &amp; Syn\" taxId=\"5260001122\"/>"
                    + "<parcels><parcel tracking=\"P1\" weight=\"1.20\" cod=\"false\"/></parcels>"
                    + "</manifest>", newExporter().dispatchManifest(manifest(P1)));
        }

        /** Łapie budowniczego, który przy kolejnych paczkach dodaje węzeł o poziom za głęboko albo za płytko. */
        @Test
        @DisplayName("trzy paczki: rodzeństwo pod parcels, w kolejności z manifestu")
        void withThreeParcels() {
            assertEquals("<manifest id=\"M-17\" date=\"2026-03-30\">"
                    + "<shipper name=\"Kowalski &amp; Syn\" taxId=\"5260001122\"/>"
                    + "<parcels>"
                    + "<parcel tracking=\"P1\" weight=\"1.20\" cod=\"false\"/>"
                    + "<parcel tracking=\"P2\" weight=\"0.5\" cod=\"true\"/>"
                    + "<parcel tracking=\"P3\" weight=\"12.000\" cod=\"false\"/>"
                    + "</parcels>"
                    + "</manifest>", newExporter().dispatchManifest(manifest(P1, P2, P3)));
        }

        /** Łapie budowniczego, który zbiera atrybuty w {@code HashMap}: kolejność zależy wtedy od haszy nazw. */
        @Test
        @DisplayName("atrybuty paczki w kolejności tracking, weight, cod")
        void parcelAttributesKeepOrder() {
            assertTrue(newExporter().dispatchManifest(manifest(P2))
                    .contains("<parcel tracking=\"P2\" weight=\"0.5\" cod=\"true\"/>"));
        }

        /** Łapie budowniczego, który skleja napisy zamiast korzystać z węzłów, i gubi zamianę znaków specjalnych. */
        @Test
        @DisplayName("znak & w nazwie nadawcy zapisany jako &amp;")
        void shipperNameIsEscaped() {
            assertTrue(newExporter().dispatchManifest(manifest()).contains("name=\"Kowalski &amp; Syn\""));
        }
    }

    @Nested
    @DisplayName("manifest zwrotów i etykieta")
    class ReturnsAndLabel {
        /**
         * Charakteryzacja: stary kod tworzy węzeł nadawcy, ale nie dodaje go do drzewa (zapomniane {@code add}).
         * Przepisanie metody „tak jak manifest nadania” dodałoby nadawcę, a to zmiana zachowania.
         */
        @Test
        @DisplayName("manifest zwrotów nie zawiera nadawcy ani atrybutu cod")
        void returnManifestHasNoShipper() {
            assertEquals("<manifest id=\"M-17\" type=\"return\">"
                    + "<parcels>"
                    + "<parcel tracking=\"P1\" weight=\"1.20\"/>"
                    + "<parcel tracking=\"P2\" weight=\"0.5\"/>"
                    + "</parcels>"
                    + "</manifest>", newExporter().returnManifest(manifest(P1, P2)));
        }

        @Test
        @DisplayName("etykieta: nadawca i paczka obok siebie")
        void parcelLabel() {
            assertEquals("<label manifest=\"M-17\">"
                    + "<shipper name=\"Kowalski &amp; Syn\"/>"
                    + "<parcel tracking=\"P2\" weight=\"0.5\" cod=\"true\"/>"
                    + "</label>", newExporter().parcelLabel(manifest(P1, P2), P2));
        }
    }
}
