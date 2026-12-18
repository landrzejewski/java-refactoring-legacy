package pl.training.workshop.m8.s03_preparatory;

import java.math.BigDecimal;

public record CartLine(String sku, int quantity, BigDecimal unitPrice) {
}
