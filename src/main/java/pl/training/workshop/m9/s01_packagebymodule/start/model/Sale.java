package pl.training.workshop.m9.s01_packagebymodule.start.model;

import pl.training.workshop.shared.Money;

public record Sale(String screeningId, String email, int tickets, Money total) {
}
