package pl.training.workshop.m4.s09_extractclass.step2;

import java.util.Locale;

/**
 * Klient od kroku 2: dane i zachowanie mają jednego właściciela.
 *
 * <p>contactLine i formattedPhone przeszły tu z Booking (Move Method). Obie czytają własne pola,
 * a formattedPhone może być prywatne, bo używa go tylko contactLine. Rekord nie zna Booking,
 * więc nie ma cyklu zależności.
 */
public record Customer(String name, String email, String phone) {
    public String contactLine() {
        return name + " <" + email.trim().toLowerCase(Locale.ROOT) + ">, tel. " + formattedPhone();
    }

    private String formattedPhone() {
        String digits = phone.replaceAll("\\D", "");
        String local = digits.substring(digits.length() - 9);
        return local.substring(0, 3) + "-" + local.substring(3, 6) + "-" + local.substring(6);
    }
}
