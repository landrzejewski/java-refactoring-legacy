package pl.training.exercises.m8.ex01a_tax_engine.solution;

import pl.training.exercises.m8.ex01a_tax_engine.Invoice;
import pl.training.exercises.m8.ex01a_tax_engine.Money;

/** Abstrakcja przed wymienianym obliczeniem VAT, w typach docelowych ({@link Money}), jak na slajdzie 8.1. */
interface TaxCalculator {
    Money taxFor(Invoice invoice);
}
