package pl.training.workshop.m6.s08_observer;

import java.math.BigDecimal;

/** Program lojalnościowy: punkty za wartość zamówienia. */
public interface LoyaltyProgram {
    void addPoints(String customerId, BigDecimal amount);
}
