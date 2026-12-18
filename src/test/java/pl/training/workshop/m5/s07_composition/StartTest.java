package pl.training.workshop.m5.s07_composition;

import java.util.List;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m5.s07_composition.start.RecommendationService;
import pl.training.workshop.m5.s07_composition.start.ViewedProductsTracker;

@DisplayName("m5/s07 start")
final class StartTest extends CompositionContractTest {
    @Override
    protected ViewedProducts newTracker() {
        return new ViewedProductsTracker();
    }

    @Override
    protected Recommendations newRecommendations(List<String> bestsellers) {
        return new RecommendationService(bestsellers);
    }
}
