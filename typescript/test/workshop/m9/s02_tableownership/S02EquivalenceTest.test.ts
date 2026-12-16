import { describe } from 'vitest';

import type { CinemaApi } from '../../../../src/workshop/m9/s02_tableownership/CinemaApi.js';
import * as start from '../../../../src/workshop/m9/s02_tableownership/start/CinemaApp.js';
import * as step1 from '../../../../src/workshop/m9/s02_tableownership/step1/CinemaApp.js';
import * as step2 from '../../../../src/workshop/m9/s02_tableownership/step2/CinemaApp.js';
import * as step3 from '../../../../src/workshop/m9/s02_tableownership/step3/CinemaApp.js';
import { IllegalArgumentError } from '../../../../src/shared/errors.js';
import { Scene } from '../../support/scene.js';

function execute(cinema: CinemaApi, command: string): string {
  const [name, argument = ''] = command.split(' ');
  switch (name) {
    case 'book':
      return cinema.book('anna@kino.pl', parseInt(argument, 10));
    case 'pay':
      return cinema.pay(argument);
    case 'points':
      return cinema.payWithPoints(argument);
    default:
      throw new IllegalArgumentError(command);
  }
}

function of(app: () => CinemaApi): (commands: string[]) => string {
  return (commands) => {
    const cinema = app();
    const log = commands.map((command) => `${execute(cinema, command)} | `).join('');
    return `${log}${cinema.revenueReport()} | anna=${cinema.points('anna@kino.pl')}`;
  };
}

/** Zmiana właściciela zapisu i odczytu nie zmienia wyników: każdy wariant przechodzi te same scenariusze. */
describe('S02EquivalenceTest', () => {
  describe('everyStepBehavesTheSame', () => {
    Scene.variants<string[], string>()
      .variant('start', of(() => new start.CinemaApp()))
      .variant('step1', of(() => new step1.CinemaApp()))
      .variant('step2', of(() => new step2.CinemaApp()))
      .variant('step3', of(() => new step3.CinemaApp()))
      .expect('płatność nalicza punkty', ['book 80', 'pay B1'],
        'B1 | PAID 80 | 1 paid, revenue 80 | anna=8')
      .expect('nieopłacona rezerwacja nie wchodzi do raportu', ['book 80', 'book 45', 'pay B2'],
        'B1 | B2 | PAID 45 | 1 paid, revenue 45 | anna=4')
      .expect('darmowy bilet zużywa punkty i ma kwotę 0', ['book 120', 'pay B1', 'book 40', 'points B2'],
        'B1 | PAID 120 | B2 | PAID WITH POINTS | 2 paid, revenue 120 | anna=2')
      .expect('za mało punktów niczego nie zmienia', ['book 80', 'pay B1', 'book 40', 'points B2'],
        'B1 | PAID 80 | B2 | ERROR: not enough points | 1 paid, revenue 80 | anna=8')
      .expect('nie można zapłacić dwa razy', ['book 80', 'pay B1', 'pay B1', 'points B1'],
        'B1 | PAID 80 | ERROR: PAID | ERROR: PAID | 1 paid, revenue 80 | anna=8')
      .tests();
  });
});
