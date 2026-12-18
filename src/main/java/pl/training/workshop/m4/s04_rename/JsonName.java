package pl.training.workshop.m4.s04_rename;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Jawna nazwa pola w JSON, odpowiednik {@code @JsonProperty} z Jacksona albo {@code @Column(name = ...)} z JPA.
 * Odłącza nazwę zewnętrzną od nazwy w kodzie (slajd „Nazwy widoczne poza kodem źródłowym”).
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface JsonName {
    String value();
}
