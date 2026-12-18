package pl.training.workshop.m5.s07_composition;

import java.util.List;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m5.s07_composition.step1.RecommendationService;
import pl.training.workshop.m5.s07_composition.step1.ViewedProductsTracker;

@DisplayName("m5/s07 step1")
final class Step1Test extends CompositionContractTest {
    @Override
    protected ViewedProducts newTracker() {
        return new ViewedProductsTracker();
    }

    @Override
    protected Recommendations newRecommendations(List<String> bestsellers) {
        return new RecommendationService(bestsellers);
    }
}
