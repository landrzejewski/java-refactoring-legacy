package pl.training.workshop.m8.s04_adr_living_docs.step4;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import pl.training.workshop.m8.s04_adr_living_docs.TransitionalElement;

/**
 * Rejestr elementów przejściowych w kodzie - źródło prawdy. Dokument {@code docs/transitional-elements.md}
 * jest z niego generowany ({@link #main}); test porównuje plik z {@link #markdown()} i pada przy rozjeździe.
 */
public final class TransitionalElements {
    public static final List<TransitionalElement> ALL = List.of(
            new TransitionalElement("notification.PriceDropMailer#LEGACY_SUBJECT", "zespół Powiadomienia",
                    "filtry pocztowe klientów B2B przeniesione na nowy temat wiadomości"),
            new TransitionalElement("PriceAlertsApp#wireListenersSynchronously", "zespół Cennik",
                    "kolejka zdarzeń wdrożona (ADR-0002)"));

    private TransitionalElements() {
    }

    /** Treść dokumentu wygenerowana z rejestru. */
    public static String markdown() {
        StringBuilder out = new StringBuilder();
        out.append("# Elementy przejściowe: ceny i powiadomienia\n\n");
        out.append("Plik generowany z `TransitionalElements` - nie edytuj ręcznie.\n\n");
        out.append("| element | właściciel | warunek usunięcia |\n");
        out.append("| --- | --- | --- |\n");
        for (TransitionalElement element : ALL) {
            out.append("| `").append(element.name()).append("` | ").append(element.owner())
                    .append(" | ").append(element.removeWhen()).append(" |\n");
        }
        return out.toString();
    }

    /** Generuje dokument: argument to ścieżka pliku {@code docs/transitional-elements.md} wariantu. */
    public static void main(String[] args) throws IOException {
        Files.writeString(Path.of(args[0]), markdown());
    }
}
