package pl.training.exercises.m4.ex04_inventory_names;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Jawna nazwa kolumny w CSV. Odłącza nazwę zewnętrzną od nazwy pola w kodzie. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface CsvColumn {
    String value();
}
