package pl.training.workshop.m8.s05_quality_gate.step1;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import pl.training.workshop.m8.s05_quality_gate.DeliveryFees;

/**
 * Krok 1: kod bez zmian, ale bramka jakości ma stan bazowy ({@code quality-baseline.txt}). Znane naruszenia
 * nie blokują pracy, każde nowe zatrzymuje build, a każde naprawione trzeba usunąć z listy.
 */
public class DeliveryZones implements DeliveryFees {

    @Override
    public BigDecimal feeFor(String country) {
        String zone = zoneOf(country);
        System.out.println("strefa " + zone + " dla " + country);
        // TODO strefa Z4 dla Skandynawii
        if (zone.equals("Z1")) {
            return new BigDecimal("14.99");
        }
        if (zone.equals("Z2")) {
            return new BigDecimal("24.99");
        }
        return new BigDecimal("49.99");
    }

    String zoneOf(String country) {
        String zone;
        switch (country) {
            case "PL":
            case "CZ":
                zone = "Z1";
                break;
            case "SK":
                zone = "Z2";
            case "DE":
                zone = "Z2";
                break;
            default:
                zone = "Z3";
        }
        return zone;
    }

    @Override
    public String label(String country) {
        return String.format(new Locale("pl", "PL"), "%s: %.2f zł", zoneOf(country), feeFor(country));
    }

    @Override
    public List<String> supportedCountries() {
        List countries = new ArrayList();
        countries.add("PL");
        countries.add("CZ");
        countries.add("SK");
        countries.add("DE");
        return countries;
    }
}
