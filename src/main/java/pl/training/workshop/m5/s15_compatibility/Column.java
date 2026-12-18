package pl.training.workshop.m5.s15_compatibility;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Stabilny kontrakt sceny s15 (wspólny dla start i wszystkich kroków): adnotacja kolumny eksportu.
 *
 * Czytana refleksją w czasie działania, tak jak adnotacje w ORM, JSON czy CSV. Ma {@code @Target(METHOD)},
 * więc {@code @Inherited} nic by tu nie dał: Java dziedziczy tylko adnotacje klas, nie metod.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Column {
    String value();
}
