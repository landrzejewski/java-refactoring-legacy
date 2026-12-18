package pl.training.workshop.m5.s07_composition;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.workshop.m5.s07_composition.step3.RecommendationService;
import pl.training.workshop.m5.s07_composition.step3.ViewedProductsTracker;

@DisplayName("m5/s07 step3")
final class Step3Test extends CompositionContractTest {
    @Override
    protected ViewedProducts newTracker() {
        return new ViewedProductsTracker();
    }

    @Override
    protected Recommendations newRecommendations(List<String> bestsellers) {
        return new RecommendationService(bestsellers);
    }

    @Override
    protected boolean equalsByContent() {
        return false; // equals z Object - świadoma zmiana, osobny commit i osobny test
    }

    /** Łapie zwracanie wewnętrznego zbioru zamiast kopii: klient mógłby ominąć liczenie wyświetleń. */
    @Test
    @DisplayName("zmiana snapshotu nie zmienia trackera")
    void snapshotIsDetached() {
        ViewedProductsTracker tracker = new ViewedProductsTracker();
        tracker.add("P1");
        Set<String> snapshot = tracker.viewedSnapshot();
        assertThrows(UnsupportedOperationException.class, () -> snapshot.add("P9"));
        tracker.add("P2");
        assertFalse(snapshot.contains("P2"));
        assertEquals(2, tracker.viewCount());
        assertFalse(tracker.contains("P9"));
    }
}
