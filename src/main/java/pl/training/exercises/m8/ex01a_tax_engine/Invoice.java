package pl.training.exercises.m8.ex01a_tax_engine;

import java.util.List;

public record Invoice(String number, List<InvoiceLine> lines) {
}
