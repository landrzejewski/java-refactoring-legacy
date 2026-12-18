package pl.training.workshop.m6.s01_strategy.step3;

/**
 * Krok 3 (Extract Class): jedno miejsce, które zamienia nazwę programu z konfiguracji kina na strategię.
 * To prosta fabryka strategii; {@code switch} po napisie został tylko tutaj.
 *
 * <p>Strategie nie mają pól, więc każda istnieje w jednej, współdzielonej instancji (test
 * {@code strategiesAreSharedBecauseTheyAreStateless}). Tu trafiła też walidacja {@code program == null},
 * bo kontekst nie widzi już nazwy programu.
 *
 * <p>W prawdziwej aplikacji {@code forName} wywołałby raz, przy starcie, kod składający obiekty
 * (korzeń kompozycji), z nazwą programu z konfiguracji. W scenie robi to {@code PriceBoard} przy każdym
 * żądaniu, bo test podaje program w {@code PriceRequest}.
 */
public final class DiscountPrograms {
    private static final DiscountPolicy STANDARD = new StandardDiscount();
    private static final DiscountPolicy STUDENT_WEEK = new StudentWeekDiscount(STANDARD);
    private static final DiscountPolicy PREMIERE = new PremiereDiscount();

    private DiscountPrograms() {
    }

    public static DiscountPolicy forName(String program) {
        if (program == null) {
            throw new IllegalArgumentException("program must not be null");
        }
        return switch (program) {
            case "STANDARD" -> STANDARD;
            case "STUDENT_WEEK" -> STUDENT_WEEK;
            case "PREMIERE" -> PREMIERE;
            default -> throw new IllegalArgumentException("unknown program: " + program);
        };
    }
}
