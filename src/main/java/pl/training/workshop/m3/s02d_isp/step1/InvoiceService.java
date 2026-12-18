package pl.training.workshop.m3.s02d_isp.step1;

/**
 * Krok 1: stary interfejs rozszerza trzy interfejsy ról. Implementacja i klienci bez zmian - wszystko się
 * kompiluje, a klientów można przełączać na węższe typy pojedynczo (slajd 3.2 „ISP: interfejsy ról”).
 */
public interface InvoiceService extends InvoiceIssuing, Receivables, RevenueReport {
}
