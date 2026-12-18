package pl.training.workshop.m5.s10_compatibility_bridge.step1;

import java.util.List;

/**
 * „Zewnętrzny” moduł zespołu promocji, budowany i wdrażany osobno. Zna tylko {@code register(Object)} i tej klasy
 * w scenie nie zmieniamy: jest skompilowana z wywołaniem o deskryptorze {@code register(Ljava/lang/Object;)V}.
 */
public class PromoModule {
    public void install(DiscountRuleRegistry registry) {
        List<Object> rules = List.of(new BlackFridayRule());
        for (Object rule : rules) {
            registry.register(rule);
        }
    }
}
