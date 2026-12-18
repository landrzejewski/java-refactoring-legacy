package pl.training.workshop.m6.s10_adapter.step1;

import java.math.BigDecimal;

/**
 * Cel (Target): interfejs płatności w języku sklepu - zamówienie, kwota w złotych, wynik jako zwykła wartość.
 *
 * <p>Interfejs NIE obiecuje idempotencji: żaden z obecnych dostawców nie chroni przed podwójnym obciążeniem
 * przy ponowieniu, a adapter nie doda właściwości, której usługa nie ma (slajd „Zakres tłumaczenia w adapterze”).
 */
interface PaymentGateway {
    PaymentResult charge(String orderId, BigDecimal amount);
}
