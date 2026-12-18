package pl.training.workshop.m5.s07_composition;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Tracker oglądanych produktów i rekomendacje. Wspólne dla start i wszystkich kroków. Testy wołają tracker
 * wyłącznie przez {@link ViewedProducts}, a więc przez metody nadpisane w każdym wariancie.
 */
abstract class CompositionContractTest {
    private static final List<String> BESTSELLERS = List.of("P1", "P2", "P3", "P4", "P5");

    /** Hook wariantu: {@code new ViewedProductsTracker()}. */
    protected abstract ViewedProducts newTracker();

    /** Hook wariantu: {@code new RecommendationService(bestsellers)}. */
    protected abstract Recommendations newRecommendations(List<String> bestsellers);

    /**
     * Czy dwa trackery z tymi samymi produktami są równe. Dopóki tracker jest {@code HashSet}, tak (równość
     * zbiorów). Po usunięciu {@code extends} (krok 3) {@code equals} pochodzi z {@code Object}. To skutek
     * kompozycji opisany na slajdzie 5.7, a więc świadoma zmiana zachowania - nadpisana w {@code Step3Test}.
     */
    protected boolean equalsByContent() {
        return true;
    }

    @Nested
    @DisplayName("liczenie wyświetleń")
    class Counting {
        /**
         * Łapie „uzupełnienie” brakującego nadpisania jak w CountingSet Blocha: {@code addAll} dodające
         * {@code c.size()} i wołające {@code super.addAll}, które samo woła {@code add} - licznik wynosi 6.
         */
        @Test
        @DisplayName("addAll trzech nowych produktów liczy 3 wyświetlenia, nie 6")
        void addAllCountsEachProductOnce() {
            ViewedProducts tracker = newTracker();
            tracker.addAll(List.of("P1", "P2", "P3"));
            assertEquals(3, tracker.viewCount());
            assertEquals(3, tracker.size());
        }

        @Test
        @DisplayName("powtórne wyświetlenie liczy się, ale nie zmienia liczby produktów")
        void repeatedViewsAreCounted() {
            ViewedProducts tracker = newTracker();
            assertTrue(tracker.add("P1"));
            assertFalse(tracker.add("P1"));
            tracker.addAll(List.of("P1", "P2"));
            assertEquals(4, tracker.viewCount());
            assertEquals(2, tracker.size());
        }

        /** Łapie {@code addAll} jako pętlę, która zwraca wynik ostatniego {@code add} albo zawsze true. */
        @Test
        @DisplayName("addAll zwraca true, gdy choć jeden produkt był nowy")
        void addAllReportsChange() {
            ViewedProducts tracker = newTracker();
            tracker.add("P2");
            assertTrue(tracker.addAll(List.of("P1", "P2")));
            assertFalse(tracker.addAll(List.of("P1", "P2")));
        }

        @Test
        @DisplayName("contains widzi produkty dodane przez add i addAll")
        void containsSeesAllProducts() {
            ViewedProducts tracker = newTracker();
            tracker.add("P1");
            tracker.addAll(List.of("P2"));
            assertTrue(tracker.contains("P1"));
            assertTrue(tracker.contains("P2"));
            assertFalse(tracker.contains("P3"));
        }
    }

    @Nested
    @DisplayName("rekomendacje")
    class Recommending {
        /**
         * Łapie odwrotną kolejność kroków: pole i delegacja (krok 2), gdy klient nadal dostaje sam tracker jako
         * {@code Set}. {@code removeAll} przegląda wtedy tracker odziedziczonym iteratorem, który widzi pusty
         * zbiór, i niczego nie usuwa.
         */
        @Test
        @DisplayName("rekomendacje pomijają obejrzane produkty")
        void recommendationsSkipViewed() {
            ViewedProducts tracker = newTracker();
            tracker.add("P2");
            tracker.addAll(List.of("P4"));
            assertEquals(List.of("P1", "P3", "P5"), newRecommendations(BESTSELLERS).recommendFor(tracker, 3));
        }

        @Test
        @DisplayName("rekomendowanie nie liczy się jako wyświetlenie")
        void recommendingDoesNotCountViews() {
            ViewedProducts tracker = newTracker();
            tracker.add("P1");
            newRecommendations(BESTSELLERS).recommendFor(tracker, 2);
            assertEquals(1, tracker.viewCount());
            assertEquals(1, tracker.size());
        }
    }

    @Nested
    @DisplayName("tożsamość")
    class Identity {
        @Test
        @DisplayName("dwa trackery z tymi samymi produktami: równe jako zbiory (start-step2), różne po kroku 3")
        void equalityOfTrackers() {
            ViewedProducts first = newTracker();
            ViewedProducts second = newTracker();
            first.add("P1");
            second.add("P1");
            if (equalsByContent()) {
                assertEquals(first, second);
                Set<Object> distinct = new HashSet<>(List.of(first, second));
                assertEquals(1, distinct.size()); // HashSet klienta traktuje oba trackery jak jeden element
            } else {
                assertNotEquals(first, second);
            }
        }
    }
}
