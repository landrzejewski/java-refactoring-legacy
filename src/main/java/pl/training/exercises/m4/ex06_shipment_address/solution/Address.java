package pl.training.exercises.m4.ex06_shipment_address.solution;

/**
 * Rozwiązanie: adres odbiorcy jako obiekt wartości. Reguły, które używały tylko pól adresu (kraj krajowy,
 * strefa sortowni, linie etykiety), przeszły razem z polami.
 */
public record Address(String street, String city, String postalCode, String country) {

    public boolean isDomestic() {
        return "PL".equalsIgnoreCase(country);
    }

    /** Strefa w sortowni: pierwsza cyfra polskiego kodu pocztowego albo strefa zagraniczna. */
    public String postalZone() {
        return isDomestic() ? "STREFA-" + postalCode.charAt(0) : "STREFA-ZAGR";
    }

    String labelLines() {
        return street + "\n" + postalCode + " " + city + (isDomestic() ? "" : ", " + country.toUpperCase());
    }
}
