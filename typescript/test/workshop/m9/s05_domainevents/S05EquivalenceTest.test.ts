import { describe } from 'vitest';

import type { CinemaApi } from '../../../../src/workshop/m9/s05_domainevents/CinemaApi.js';
import { Faults } from '../../../../src/workshop/m9/s05_domainevents/Faults.js';
import * as start from '../../../../src/workshop/m9/s05_domainevents/start/CinemaApp.js';
import * as step1 from '../../../../src/workshop/m9/s05_domainevents/step1/CinemaApp.js';
import * as step2 from '../../../../src/workshop/m9/s05_domainevents/step2/CinemaApp.js';
import * as step3 from '../../../../src/workshop/m9/s05_domainevents/step3/CinemaApp.js';
import { Scene } from '../../support/scene.js';

function execute(cinema: CinemaApi, command: string): string {
  const [name, argument = ''] = command.split(' ');
  return name === 'book' ? cinema.book('anna@kino.pl', parseInt(argument, 10)) : cinema.pay(argument);
}

function of(app: (faults: Faults) => CinemaApi): (commands: string[]) => string {
  return (commands) => {
    const cinema = app(new Faults());
    const log = commands.map((command) => `${execute(cinema, command)} | `).join('');
    cinema.deliverEvents();
    return `${log}points ${cinema.points('anna@kino.pl')} | [${cinema.mails().join(', ')}]`
      + ` | [${cinema.cardCharges().join(', ')}]`;
  };
}

/** Bez awarii, po dostarczeniu zdarzeń, każdy wariant kończy w tym samym stanie. */
describe('S05EquivalenceTest', () => {
  describe('everyStepEndsInTheSameState', () => {
    Scene.variants<string[], string>()
      .variant('start', of((faults) => new start.CinemaApp(faults)))
      .variant('step1', of((faults) => new step1.CinemaApp(faults)))
      .variant('step2', of((faults) => new step2.CinemaApp(faults)))
      .variant('step3', of((faults) => new step3.CinemaApp(faults)))
      .expect('jedna płatność', ['book 80', 'pay B1'],
        'B1 | PAID 80 | points 8 | [anna@kino.pl: bilety B1] | [B1 80]')
      .expect('dwie płatności', ['book 80', 'book 45', 'pay B2', 'pay B1'],
        'B1 | B2 | PAID 45 | PAID 80 | points 12 | '
          + '[anna@kino.pl: bilety B2, anna@kino.pl: bilety B1] | [B2 45, B1 80]')
      .expect('druga płatność za to samo jest odrzucana', ['book 80', 'pay B1', 'pay B1'],
        'B1 | PAID 80 | ERROR: PAID | points 8 | [anna@kino.pl: bilety B1] | [B1 80]')
      .expect('sama rezerwacja nie wywołuje skutków', ['book 80'], 'B1 | points 0 | [] | []')
      .tests();
  });
});
