package pl.training.workshop.m6.s15b_visitor_sealed.step4;

import java.math.BigDecimal;

record Food(String name, BigDecimal net) implements Item {
}
