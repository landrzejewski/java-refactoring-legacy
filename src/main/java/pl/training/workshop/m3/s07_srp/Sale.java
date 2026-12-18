package pl.training.workshop.m3.s07_srp;

import java.math.BigDecimal;

/**
 * Stabilny kontrakt sceny: sprzedaż na jeden seans, kwoty brutto. Jeden tytuł może mieć kilka
 * seansów w ciągu dnia, więc raport sumuje sprzedaż po tytule.
 *
 * @param title         tytuł filmu
 * @param tickets       liczba sprzedanych biletów
 * @param ticketRevenue przychód z biletów brutto (VAT 8%)
 * @param barRevenue    przychód z baru brutto (VAT 23%)
 */
public record Sale(String title, int tickets, BigDecimal ticketRevenue, BigDecimal barRevenue) {
}
