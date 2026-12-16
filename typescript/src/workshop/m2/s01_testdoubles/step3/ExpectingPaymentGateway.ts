import type { Money } from '../../../shared/Money.js';
import type { Checks } from '../Checks.js';
import type { PaymentGateway } from '../Ports.js';

/**
 * Mock: z góry zna oczekiwany protokół i sam go weryfikuje. Używamy go tylko tutaj, bo liczba obciążeń karty
 * jest częścią kontraktu, a nie szczegółem implementacji.
 */
export class ExpectingPaymentGateway implements PaymentGateway {
  private calls = 0;

  constructor(
    private readonly expectedCard: string,
    private readonly expectedAmount: Money,
    private readonly checks: Checks,
  ) {}

  charge(card: string, amount: Money): string {
    this.calls++;
    this.checks.equal('karta', this.expectedCard, card);
    this.checks.equal('kwota obciążenia', this.expectedAmount, amount);
    return 'AUTH-7';
  }

  verify(): void {
    this.checks.equal('dokładnie jedno obciążenie', 1, this.calls);
  }
}
