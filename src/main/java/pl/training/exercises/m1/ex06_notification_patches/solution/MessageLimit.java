package pl.training.exercises.m1.ex06_notification_patches.solution;

/**
 * Podpis i limit 160 znaków - jedna reguła zamiast dwóch kopii (SMS i push), z własnymi testami. Podpis jest
 * doklejany PRZED skróceniem, więc długa treść może go ściąć - tak było w obu kopiach.
 */
public final class MessageLimit {
    public static final int MAX_LENGTH = 160;
    static final String SIGNATURE = " -ShopLegacy";
    static final String ELLIPSIS = "...";

    private MessageLimit() {
    }

    public static String signAndFit(String text) {
        String signed = text + SIGNATURE;
        if (signed.length() > MAX_LENGTH) {
            return signed.substring(0, MAX_LENGTH - ELLIPSIS.length()) + ELLIPSIS;
        }
        return signed;
    }
}
