package pl.training.exercises.m3.ex03_loyalty_account;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.Set;
import java.util.TreeSet;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.Sources;

/** Kontrakt ćwiczenia m3/ex03. Wspólny dla start (Twój kod) i solution. */
abstract class LoyaltyContractTest {

    protected abstract Loyalty program();

    protected abstract String variantPackage();

    /** Hook: objawy w wariancie (start: oba, cel: żaden). */
    protected abstract Set<String> remainingSmells();

    private Loyalty withAccounts() {
        Loyalty program = program();
        program.open("C1", 120);
        program.open("C2", 5);
        return program;
    }

    @Test
    @DisplayName("kasa: 1 pkt = 0.10 zł, saldo spada")
    void checkoutRedemption() {
        Loyalty program = withAccounts();
        assertEquals(new BigDecimal("10.00"), program.redeemAtCheckout("C1", 100));
        assertEquals(20, program.points("C1"));
    }

    @Test
    @DisplayName("można wymienić dokładnie całe saldo")
    void wholeBalance() {
        Loyalty program = withAccounts();
        program.redeemAtHotline("C2", 5);
        assertEquals(0, program.points("C2"));
    }

    /** Ta sama reguła w kasie i na infolinii: komunikat, typ wyjątku i saldo bez zmian. */
    @Test
    @DisplayName("za mało punktów: NotEnoughPoints w obu kanałach, saldo bez zmian")
    void notEnoughPoints() {
        Loyalty program = withAccounts();
        assertEquals("not enough points: have 5, want 6",
                assertThrows(NotEnoughPoints.class, () -> program.redeemAtCheckout("C2", 6)).getMessage());
        assertEquals("not enough points: have 5, want 6",
                assertThrows(NotEnoughPoints.class, () -> program.redeemAtHotline("C2", 6)).getMessage());
        assertEquals(5, program.points("C2"));
    }

    @Test
    @DisplayName("raport tekstowy")
    void textReport() {
        assertEquals("C1: 120 pkt\nC2: 5 pkt", withAccounts().textReport());
    }

    /** Pułapka przy rozdzielaniu flagi: CSV ma nagłówek, a pusty raport tekstowy jest pusty. */
    @Test
    @DisplayName("raport CSV z nagłówkiem; puste raporty")
    void csvReport() {
        assertEquals("customer;points\nC1;120\nC2;5", withAccounts().csvReport());
        assertEquals("customer;points", program().csvReport());
        assertEquals("", program().textReport());
    }

    @Test
    @DisplayName("miara: setter salda i flaga sterująca")
    void smells() {
        Set<String> found = new TreeSet<>();
        for (var file : Sources.javaFiles(variantPackage())) {
            String text = Sources.read(file);
            if (text.contains("setPoints(")) {
                found.add("setter salda");
            }
            if (text.contains("boolean asCsv")) {
                found.add("flaga sterująca");
            }
        }
        assertEquals(new TreeSet<>(remainingSmells()), found);
    }
}
