package pl.training.workshop.m6.s04_encapsulatefactory;

import java.util.List;

import pl.training.workshop.shared.Money;

/**
 * Stabilny kontrakt sceny s04: sprzedaż miejsc na jeden seans - tytuł, cena bazowa formatu i numery rzędów.
 * Rząd 10 i dalsze to miejsca VIP (+10.00). Test sprzedaje pierwszy rząd przez {@code sell},
 * a całą listę przez {@code sellAll}, żeby sprawdzić oba miejsca tworzenia biletów.
 */
public record SeatSale(String title, Money base, List<Integer> rows) {
}
