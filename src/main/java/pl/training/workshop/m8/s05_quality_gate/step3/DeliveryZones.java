package pl.training.workshop.m8.s05_quality_gate.step3;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import pl.training.workshop.m8.s05_quality_gate.DeliveryFees;

/**
 * Krok 3: wydruk diagnostyczny usunięty z kodu dziedziny, a zadanie „strefa Z4 dla Skandynawii” przeniesione
 * do systemu zgłoszeń (LOG-77). Stan bazowy jest pusty - od teraz bramka blokuje każde naruszenie.
 */
public class DeliveryZones implements DeliveryFees {

    @Override
    public BigDecimal feeFor(String country) {
        String zone = zoneOf(country);
        if (zone.equals("Z1")) {
            return new BigDecimal("14.99");
        }
        if (zone.equals("Z2")) {
            return new BigDecimal("24.99");
        }
        return new BigDecimal("49.99");
    }

    String zoneOf(String country) {
        return switch (country) {
            case "PL", "CZ" -> "Z1";
            case "SK", "DE" -> "Z2";
            default -> "Z3";
        };
    }

    @Override
    public String label(String country) {
        return String.format(Locale.of("pl", "PL"), "%s: %.2f zł", zoneOf(country), feeFor(country));
    }

    @Override
    public List<String> supportedCountries() {
        List<String> countries = new ArrayList<>();
        countries.add("PL");
        countries.add("CZ");
        countries.add("SK");
        countries.add("DE");
        return countries;
    }
}
