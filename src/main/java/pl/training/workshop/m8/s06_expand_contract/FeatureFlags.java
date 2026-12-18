package pl.training.workshop.m8.s06_expand_contract;

/** Źródło polityk wdrożenia, podawane z zewnątrz (konfiguracja), więc zmiana nie wymaga wdrożenia kodu. */
public interface FeatureFlags {
    String FRIENDLY_GREETING = "friendly-greeting";
    String READ_SPLIT_NAME = "read-split-name";

    RolloutPolicy policy(String feature);
}
