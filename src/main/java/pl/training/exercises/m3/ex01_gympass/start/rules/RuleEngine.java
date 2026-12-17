package pl.training.exercises.m3.ex01_gympass.start.rules;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RuleEngine {

    private final Map<String, PricingRule> registry = new HashMap<>();
    private final List<RuleConfig> configs;

    public RuleEngine(String config) {
        this.configs = RuleConfig.parse(config);
    }

    public void register(PricingRule rule) {
        registry.put(rule.code(), rule);
    }

    public BigDecimal apply(BigDecimal price, Map<String, Object> context) {
        List<RuleConfig> ordered = new ArrayList<>(configs);
        ordered.sort(Comparator.comparingInt(RuleConfig::priority));
        BigDecimal result = price;
        for (RuleConfig config : ordered) {
            PricingRule rule = registry.get(config.code());
            if (rule == null) {
                throw new IllegalStateException("Nieznana regula: " + config.code());
            }
            if (rule.appliesTo(context)) {
                result = rule.apply(result, config.params());
            }
        }
        return result;
    }
}
