import { beforeEach, describe, expect, it } from 'vitest';

import type { CinemaApi } from '../../../../src/workshop/m9/s05_domainevents/CinemaApi.js';
import { Faults } from '../../../../src/workshop/m9/s05_domainevents/Faults.js';
import * as step1 from '../../../../src/workshop/m9/s05_domainevents/step1/CinemaApp.js';
import * as step2 from '../../../../src/workshop/m9/s05_domainevents/step2/CinemaApp.js';
import * as step3 from '../../../../src/workshop/m9/s05_domainevents/step3/CinemaApp.js';
import { IllegalStateError } from '../../../../src/shared/errors.js';

/** Celowe różnice między krokami: co się dzieje, gdy program lojalnościowy albo proces dostarczający zawiedzie. */
describe('S05FailureTest', () => {
  const ANNA = 'anna@kino.pl';
  let faults: Faults;

  beforeEach(() => {
    faults = new Faults();
  });

  function pointsAfterCrash(cinema: CinemaApi): number {
    cinema.pay(cinema.book(ANNA, 80));
    faults.crashBeforeMarking();
    cinema.deliverEvents();
    cinema.deliverEvents();
    return cinema.points(ANNA);
  }

  it('step1ChargesTheCardAndLosesThePayment', () => {
    // ZASTANE, tak samo jak w start: karta obciążona, a rezerwacja nadal nieopłacona
    const cinema = new step1.CinemaApp(faults);
    const booking = cinema.book(ANNA, 80);
    faults.loyaltyDown(true);

    expect(() => cinema.pay(booking)).toThrow(IllegalStateError);
    expect(cinema.cardCharges()).toEqual(['B1 80']);
    expect(cinema.status(booking)).toBe('NEW');
  });

  it('outboxSeparatesThePaymentFromTheLoyaltyFailure', () => {
    const cinema = new step2.CinemaApp(faults);
    const booking = cinema.book(ANNA, 80);
    faults.loyaltyDown(true);

    expect(cinema.pay(booking)).toBe('PAID 80');
    cinema.deliverEvents();
    expect(cinema.status(booking)).toBe('PAID');
    expect(cinema.points(ANNA)).toBe(0);

    faults.loyaltyDown(false);
    cinema.deliverEvents();
    expect(cinema.points(ANNA)).toBe(8);
  });

  it('step2CountsPointsTwiceAfterRedelivery', () => {
    // ZASTANE w kroku 2: ponowne dostarczenie powtarza skutek
    expect(pointsAfterCrash(new step2.CinemaApp(faults))).toBe(16);
  });

  it('step3IgnoresTheRepeatedEvent', () => {
    const cinema = new step3.CinemaApp(faults);
    expect(pointsAfterCrash(cinema)).toBe(8);
    expect(cinema.mails()).toEqual(['anna@kino.pl: bilety B1']);
  });
});
