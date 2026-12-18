package pl.training.exercises.m2.ex01_refund_effects;

import java.math.BigDecimal;

/** Zgłoszenie zwrotu: zamówienie, telefon klienta, zapłacona kwota i czy towar był otwarty. Nie zmieniaj. */
public record ReturnData(String id, String orderId, String phone, BigDecimal paid, boolean opened) {
}
