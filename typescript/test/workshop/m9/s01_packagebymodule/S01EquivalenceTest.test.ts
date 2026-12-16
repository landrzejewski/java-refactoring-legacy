import { describe } from 'vitest';

import type { CinemaApi } from '../../../../src/workshop/m9/s01_packagebymodule/CinemaApi.js';
import * as start from '../../../../src/workshop/m9/s01_packagebymodule/start/CinemaApp.js';
import * as step1 from '../../../../src/workshop/m9/s01_packagebymodule/step1/CinemaApp.js';
import * as step2 from '../../../../src/workshop/m9/s01_packagebymodule/step2/CinemaApp.js';
import * as step3 from '../../../../src/workshop/m9/s01_packagebymodule/step3/CinemaApp.js';
import { Scene } from '../../support/scene.js';

interface Purchase {
  readonly screeningId: string;
  readonly email: string;
  readonly tickets: number;
}

const anna = (screeningId: string, tickets: number): Purchase => ({ screeningId, email: 'anna@kino.pl', tickets });

function of(app: () => CinemaApi): (purchases: Purchase[]) => string {
  return (purchases) => {
    const cinema = app();
    const log = purchases.map((p) => `${cinema.sell(p.screeningId, p.email, p.tickets)} | `).join('');
    return `${log}${cinema.repertoire()} | anna=${cinema.points('anna@kino.pl')}`;
  };
}

/** Przeniesienie klas między katalogami i wprowadzenie API modułów nie zmienia tego, co widzi klient. */
describe('S01EquivalenceTest', () => {
  describe('everyStepBehavesTheSame', () => {
    Scene.variants<Purchase[], string>()
      .variant('start', of(() => new start.CinemaApp()))
      .variant('step1', of(() => new step1.CinemaApp()))
      .variant('step2', of(() => new step2.CinemaApp()))
      .variant('step3', of(() => new step3.CinemaApp()))
      .expect('bez zakupów', [], 'Diuna 40.00 (12); Amator 25.00 (3) | anna=0')
      .expect('dwa zakupy sumują punkty', [anna('S1', 2), anna('S2', 1)],
        'SOLD Diuna x2 80.00, points +8 | SOLD Amator x1 25.00, points +2 | '
          + 'Diuna 40.00 (10); Amator 25.00 (2) | anna=10')
      .expect('grupa 10 biletów dostaje 10% rabatu', [anna('S1', 10)],
        'SOLD Diuna x10 360.00, points +36 | Diuna 40.00 (2); Amator 25.00 (3) | anna=36')
      .expect('brak miejsc niczego nie zmienia', [anna('S2', 4)],
        'ERROR: only 3 seats left | Diuna 40.00 (12); Amator 25.00 (3) | anna=0')
      .expect('nieznany seans', [anna('S9', 1)],
        'ERROR: no screening S9 | Diuna 40.00 (12); Amator 25.00 (3) | anna=0')
      .tests();
  });
});
