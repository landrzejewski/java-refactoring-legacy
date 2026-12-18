package pl.training.exercises.m6.ex01_promotion_strategy.solution;

import java.math.BigDecimal;

import pl.training.exercises.m6.ex01_promotion_strategy.Order;

/** Strategia: rabat jednej kampanii. Dane dostaje jako parametr, nie przez referencję do serwisu. */
interface CampaignPolicy {
    BigDecimal discount(Order order);
}
