package pl.training.workshop.m8.s06_expand_contract;

import java.util.HashMap;
import java.util.Map;

/** Konfiguracja flag w teście: nieustawiona funkcja jest wyłączona. */
final class Flags implements FeatureFlags {
    private final Map<String, RolloutPolicy> policies = new HashMap<>();

    Flags set(RolloutPolicy policy) {
        policies.put(policy.feature(), policy);
        return this;
    }

    @Override
    public RolloutPolicy policy(String feature) {
        return policies.getOrDefault(feature, RolloutPolicy.off(feature));
    }
}
