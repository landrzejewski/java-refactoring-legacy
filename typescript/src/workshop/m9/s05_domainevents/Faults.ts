import { IllegalStateError } from '../../../shared/errors.js';

/** Przełączniki awarii dla testów (stabilna część sceny). */
export class Faults {
  private loyaltyFails = false;
  private crashPlanned = false;

  loyaltyDown(down: boolean): void {
    this.loyaltyFails = down;
  }

  /** Proces dostarczający padnie raz: po wysłaniu zdarzenia, a przed zapisaniem, że je wysłał. */
  crashBeforeMarking(): void {
    this.crashPlanned = true;
  }

  checkLoyalty(): void {
    if (this.loyaltyFails) {
      throw new IllegalStateError('loyalty is down');
    }
  }

  crashesNow(): boolean {
    const crash = this.crashPlanned;
    this.crashPlanned = false;
    return crash;
  }
}
