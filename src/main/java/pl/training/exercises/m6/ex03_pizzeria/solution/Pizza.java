package pl.training.exercises.m6.ex03_pizzeria.solution;

import java.math.BigDecimal;

/** Wspólny kontrakt rdzenia i wszystkich dodatków (dekoratorów). */
interface Pizza {

    BigDecimal price();

    String description();
}
