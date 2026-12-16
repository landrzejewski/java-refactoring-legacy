import type { Money } from '../../../../shared/Money.js';
import type { LoyaltyRepository } from './LoyaltyRepository.js';

/** Publiczne API programu lojalnościowego. Reguła "punkt za każde pełne 10 zł" ma tu jedynego właściciela. */
export class Loyalty {
  constructor(private readonly repository: LoyaltyRepository) {}

  points(email: string): number {
    return this.repository.find(email);
  }

  /** Nalicza punkty za zakup i zwraca, ile ich przybyło. */
  award(email: string, spent: Money): number {
    const earned = Math.trunc(spent.amount.toNumber() / 10);
    this.repository.save(email, this.repository.find(email) + earned);
    return earned;
  }
}
