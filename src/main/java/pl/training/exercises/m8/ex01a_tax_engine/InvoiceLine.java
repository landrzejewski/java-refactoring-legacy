package pl.training.exercises.m8.ex01a_tax_engine;

import java.math.BigDecimal;

/** Linia faktury. {@code reducedRate} to stawka obniżona 5% (książki), w przeciwnym razie 23%. */
public record InvoiceLine(String description, int quantity, BigDecimal unitNet, boolean reducedRate) {
}
