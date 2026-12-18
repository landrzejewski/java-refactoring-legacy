package pl.training.workshop.m4.s09_extractclass.step3;

/**
 * Krok 3: Extract Class dla płatności, od razu z danymi i zachowaniem.
 *
 * <p>Ma własny stan (karta, status), własne reguły (płatność tylko raz, maskowanie karty) i własny powód
 * zmiany (bramka płatności, wymagania PCI). Nie zna Booking: numer rezerwacji dostaje jako zwykły
 * tekst, więc nie ma referencji zwrotnej ani cyklu.
 *
 * <p>Kompromis: bookingId jest potrzebny tylko do komunikatu wyjątku, który musi zostać taki sam jak
 * w start ("Rezerwacja B-3 jest juz oplacona"). Płatność zna więc jedno zdanie o rezerwacji.
 * Alternatywą byłoby sprawdzenie w Booking przed delegowaniem, ale wtedy Payment nie pilnowałby
 * sam swojej reguły.
 */
public final class Payment {
    private String cardNumber;
    private String status = "NEW";

    public void payWith(String card, String bookingId) {
        if (!status.equals("NEW")) {
            throw new IllegalStateException("Rezerwacja " + bookingId + " jest juz oplacona");
        }
        cardNumber = card.replace(" ", "");
        status = "PAID";
    }

    public boolean isPaid() {
        return status.equals("PAID");
    }

    public String description() {
        return isPaid() ? "oplacona karta " + maskedCard() : "oczekuje";
    }

    private String maskedCard() {
        return "**** " + cardNumber.substring(cardNumber.length() - 4);
    }
}
