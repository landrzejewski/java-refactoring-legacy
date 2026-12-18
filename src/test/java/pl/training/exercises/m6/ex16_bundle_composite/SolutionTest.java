package pl.training.exercises.m6.ex16_bundle_composite;

import java.util.List;

import org.junit.jupiter.api.DisplayName;

import pl.training.exercises.m6.ex16_bundle_composite.solution.GiftSet;
import pl.training.exercises.m6.ex16_bundle_composite.solution.ProductBundle;

@DisplayName("m6/ex16 solution")
final class SolutionTest extends BundlesContractTest {
    @Override
    protected CartItem bundle(String name) {
        return new ProductBundle(name);
    }

    @Override
    protected void addToBundle(CartItem bundle, CartItem item) {
        ((ProductBundle) bundle).add(item);
    }

    @Override
    protected List<CartItem> bundleComponents(CartItem bundle) {
        return ((ProductBundle) bundle).components();
    }

    @Override
    protected CartItem giftSet(String name) {
        return new GiftSet(name);
    }

    @Override
    protected void addToGiftSet(CartItem giftSet, CartItem item) {
        ((GiftSet) giftSet).add(item);
    }

    @Override
    protected List<CartItem> giftSetContents(CartItem giftSet) {
        return ((GiftSet) giftSet).contents();
    }
}
