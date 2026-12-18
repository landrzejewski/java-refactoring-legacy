package pl.training.workshop.m4.s08_encapsulate_collection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pozycje zamówienia zapisane przed hermetyzacją kolekcji (slajdy 4.8). Testy zmieniają zamówienie tylko
 * przez kontroler koszyka i promocję - tak jak klienci w kodzie. Dwa ostatnie testy rozgałęziają oczekiwanie
 * według hooków, bo kroki 3 i 4 świadomie zmieniają zachowanie gettera i settera.
 *
 * @param <O> klasa {@code Order} wariantu
 */
abstract class OrderLinesContractTest<O extends OrderView> {
    private static final OrderLine MUG = new OrderLine("KUBEK", 2, new BigDecimal("24.50"));
    private static final OrderLine KETTLE = new OrderLine("CZAJNIK", 1, new BigDecimal("189.00"));

    protected abstract O newOrder(String id);

    /** {@code new CartController().addItem(order, line)} */
    protected abstract void addItem(O order, OrderLine line);

    /** {@code new CartController().removeItem(order, sku)} */
    protected abstract void removeItem(O order, String sku);

    /** {@code new PromotionService().addFreeGift(order)} */
    protected abstract void addFreeGift(O order);

    /** Od kroku 3 {@code lines()} zwraca niezmienną kopię. */
    protected boolean linesAreReadOnlyCopy() {
        return false;
    }

    /** Od kroku 4 {@code setLines} kopiuje otrzymaną listę. */
    protected boolean setLinesCopies() {
        return false;
    }

    @Test
    @DisplayName("suma po dodaniu i usunięciu pozycji przez koszyk")
    void totalFollowsAddAndRemove() {
        O order = newOrder("ZAM-1");
        addItem(order, MUG);
        addItem(order, KETTLE);
        assertEquals(new BigDecimal("238.00"), order.total());
        removeItem(order, "KUBEK");
        assertEquals(new BigDecimal("189.00"), order.total());
        assertEquals(List.of(KETTLE), order.lines());
    }

    /**
     * Łapie odwrócenie kroków 3 i 4 mechaniki: getter niemodyfikowalny przed przełączeniem promocji daje
     * {@code UnsupportedOperationException}, a getter zwracający zwykłą kopię po cichu gubi gratis.
     */
    @Test
    @DisplayName("promocja od 200 zł dopisuje kubek gratis - raz")
    void promotionAddsGiftOnce() {
        O order = newOrder("ZAM-2");
        addItem(order, KETTLE);
        addItem(order, MUG);
        addFreeGift(order);
        addFreeGift(order);
        assertEquals(List.of("CZAJNIK", "KUBEK", "GRATIS-KUBEK"), order.lines().stream().map(OrderLine::sku).toList());
        assertEquals(new BigDecimal("238.00"), order.total());
    }

    @Test
    @DisplayName("promocja poniżej 200 zł nic nie dodaje")
    void noGiftBelowThreshold() {
        O order = newOrder("ZAM-3");
        addItem(order, MUG);
        addFreeGift(order);
        assertEquals(List.of(MUG), order.lines());
    }

    /** Łapie przeniesienie blokady do {@code addLine} z innym wyjątkiem albo komunikatem. */
    @Test
    @DisplayName("dodanie do wysłanego zamówienia: ten sam wyjątek i komunikat, zamówienie bez zmian")
    void addingToShippedOrderIsRejected() {
        O order = newOrder("ZAM-4");
        addItem(order, MUG);
        order.ship();
        IllegalStateException error = assertThrows(IllegalStateException.class, () -> addItem(order, KETTLE));
        assertEquals("zamówienie ZAM-4 zostało już wysłane", error.getMessage());
        assertEquals(List.of(MUG), order.lines());
        assertEquals(new BigDecimal("49.00"), order.total());
    }

    @Test
    @DisplayName("usunięcie z wysłanego zamówienia też jest odrzucone")
    void removingFromShippedOrderIsRejected() {
        O order = newOrder("ZAM-5");
        addItem(order, MUG);
        order.ship();
        assertThrows(IllegalStateException.class, () -> removeItem(order, "KUBEK"));
        assertEquals(List.of(MUG), order.lines());
    }

    /**
     * Start - krok 2: getter oddaje wewnętrzną listę, więc zapis przez niego zmienia zamówienie (a suma się
     * rozjeżdża). Od kroku 3: zapis rzuca wyjątek, a lista pobrana wcześniej nie widzi późniejszych zmian.
     */
    @Test
    @DisplayName("zapis przez lines(): zmienia zamówienie (start-krok 2) albo rzuca wyjątek (od kroku 3)")
    void writingThroughGetter() {
        O order = newOrder("ZAM-6");
        addItem(order, MUG);
        List<OrderLine> lines = order.lines();
        if (linesAreReadOnlyCopy()) {
            assertThrows(UnsupportedOperationException.class, () -> lines.add(KETTLE));
            addItem(order, KETTLE);
            assertEquals(List.of(MUG), lines);
        } else {
            lines.add(KETTLE);
            assertEquals(2, order.lines().size());
            assertEquals(new BigDecimal("49.00"), order.total());
        }
    }

    /** Start - krok 3: zamówienie trzyma listę klienta. Od kroku 4: kopiuje ją i późniejsze zmiany jej nie dotyczą. */
    @Test
    @DisplayName("lista przekazana do setLines: współdzielona (start-krok 3) albo skopiowana (krok 4)")
    void setLinesAliasing() {
        O order = newOrder("ZAM-7");
        List<OrderLine> imported = new ArrayList<>(List.of(MUG));
        order.setLines(imported);
        imported.add(KETTLE);
        assertEquals(new BigDecimal("49.00"), order.total());
        assertEquals(setLinesCopies() ? 1 : 2, order.lines().size());
        assertTrue(order.lines().contains(MUG));
    }
}
