package pl.training.workshop.m5.s07_composition;

import java.util.List;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m5.s07_composition.step2.RecommendationService;
import pl.training.workshop.m5.s07_composition.step2.ViewedProductsTracker;

@DisplayName("m5/s07 step2")
final class Step2Test extends CompositionContractTest {
    @Override
    protected ViewedProducts newTracker() {
        return new ViewedProductsTracker();
    }

    @Override
    protected Recommendations newRecommendations(List<String> bestsellers) {
        return new RecommendationService(bestsellers);
    }
}
