package pl.training.workshop.m9.s04_aggregate.step1;

import java.util.List;

public record Reservation(String id, Screening screening, String customer, List<String> seats) {
}
