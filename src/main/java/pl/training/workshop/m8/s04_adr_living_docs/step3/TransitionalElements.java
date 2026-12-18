package pl.training.workshop.m8.s04_adr_living_docs.step3;

import java.util.List;

import pl.training.workshop.m8.s04_adr_living_docs.TransitionalElement;

/**
 * Rejestr elementów przejściowych w kodzie - źródło prawdy dla dokumentu {@code docs/transitional-elements.md}.
 * Kto dodaje przełącznik, trasę albo stary format, dopisuje go tutaj z właścicielem i warunkiem usunięcia.
 */
public final class TransitionalElements {
    public static final List<TransitionalElement> ALL = List.of(
            new TransitionalElement("notification.PriceDropMailer#LEGACY_SUBJECT", "zespół Powiadomienia",
                    "filtry pocztowe klientów B2B przeniesione na nowy temat wiadomości"),
            new TransitionalElement("PriceAlertsApp#wireListenersSynchronously", "zespół Cennik",
                    "kolejka zdarzeń wdrożona (ADR-0002)"));

    private TransitionalElements() {
    }
}
