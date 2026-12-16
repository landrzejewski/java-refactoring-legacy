import type { Money } from '../../shared/Money.js';

// Współpracownicy sprzedaży (stabilna część sceny). W teście każdego z nich zastępuje obiekt zastępczy.

export interface PriceList {
  priceOf(screeningId: string): Money;
}

export interface PaymentGateway {
  /** Obciąża kartę i zwraca numer autoryzacji. */
  charge(card: string, amount: Money): string;
}

export interface SaleRepository {
  /** Zapisuje sprzedaż i zwraca jej numer. */
  save(sale: Sale): string;
}

export interface ReceiptSender {
  send(email: string, text: string): void;
}

export interface Sale {
  readonly screeningId: string;
  readonly tickets: number;
  readonly total: Money;
  readonly authorization: string;
}
