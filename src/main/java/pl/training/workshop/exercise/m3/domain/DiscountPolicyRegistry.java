package pl.training.workshop.exercise.m3.domain;

import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public final class DiscountPolicyRegistry {
    private final Map<String, Supplier<DiscountPolicy>> policies = new HashMap<>();

    public DiscountPolicyRegistry() {
        register("long-rental", LongRentalDiscount::new);
    }

    public void register(String code, Supplier<DiscountPolicy> policy) {
        policies.put(code, policy);
    }

    public List<DiscountPolicy> resolve(String configuration) {
        return Arrays.stream(configuration.split(","))
                .map(String::trim)
                .map(this::create)
                .sorted(Comparator.comparingInt(DiscountPolicy::priority))
                .toList();
    }

    private DiscountPolicy create(String code) {
        Supplier<DiscountPolicy> policy = policies.get(code);
        if (policy == null) {
            throw new IllegalArgumentException("nieznana polityka rabatowa: " + code);
        }
        return policy.get();
    }
}
