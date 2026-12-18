package pl.training.workshop.m3.s01b_kiss.step4;

/**
 * Numer zwrotu {@code ZW-RRRR-NNNNNN}. Dłużej niż wyrażenie regularne, ale każda reguła ma nazwę, a błąd
 * w jednej z nich widać od razu (4 reguły prostego projektu Becka: najpierw testy, potem zamiar autora).
 */
final class ReturnNumber {
    private static final String PREFIX = "ZW";
    private static final String NO_SEQUENCE = "000000";

    private ReturnNumber() {
    }

    static boolean isValid(String number) {
        if (number == null) {
            return false;
        }
        String[] parts = number.split("-", -1);
        return parts.length == 3 && parts[0].equals(PREFIX) && isYear(parts[1]) && isSequence(parts[2]);
    }

    /** Rok 2000-2099. */
    private static boolean isYear(String text) {
        return text.length() == 4 && text.startsWith("20") && isAsciiDigits(text);
    }

    /** Sześć cyfr, ale nie same zera. */
    private static boolean isSequence(String text) {
        return text.length() == 6 && isAsciiDigits(text) && !text.equals(NO_SEQUENCE);
    }

    /** Tylko 0-9. {@code Character.isDigit} przepuściłby cyfry z innych alfabetów, a {@code \d} w regexie nie. */
    private static boolean isAsciiDigits(String text) {
        return text.chars().allMatch(c -> c >= '0' && c <= '9');
    }
}
