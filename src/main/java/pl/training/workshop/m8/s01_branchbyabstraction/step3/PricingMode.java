package pl.training.workshop.m8.s01_branchbyabstraction.step3;

/**
 * Krok 3: przełącznik implementacji - jawny typ zamiast boolean.
 * <p>
 * Nazwane wartości mówią, co jest wybierane, i dają się rozszerzyć (np. o tryb cienia ze sceny s03).
 * Przełącznik jest elementem przejściowym: w prawdziwym projekcie dostaje właściciela i warunek
 * usunięcia. Tu usuwa go krok 4.
 */
public enum PricingMode {
    LEGACY,
    MODERN
}
