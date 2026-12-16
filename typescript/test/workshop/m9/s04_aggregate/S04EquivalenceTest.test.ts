import { describe } from 'vitest';

import type { CinemaApi } from '../../../../src/workshop/m9/s04_aggregate/CinemaApi.js';
import * as start from '../../../../src/workshop/m9/s04_aggregate/start/CinemaApp.js';
import * as step1 from '../../../../src/workshop/m9/s04_aggregate/step1/CinemaApp.js';
import * as step2 from '../../../../src/workshop/m9/s04_aggregate/step2/CinemaApp.js';
import * as step3 from '../../../../src/workshop/m9/s04_aggregate/step3/CinemaApp.js';
import { Scene } from '../../support/scene.js';

function execute(cinema: CinemaApi, command: string): string {
  const [name, who = '', seats = ''] = command.split(' ');
  switch (name) {
    case 'kasa':
      return cinema.boxOffice(who, seats.split(','));
    case 'web':
      return cinema.web(who, seats.split(','));
    default:
      return cinema.cancel(who);
  }
}

function of(app: () => CinemaApi): (commands: string[]) => string {
  return (commands) => {
    const cinema = app();
    const log = commands.map((command) => `${execute(cinema, command)} | `).join('');
    return log + cinema.takenSeats().join(',');
  };
}

/** Te same reguły miejsc w każdym wariancie i w obu kanałach sprzedaży. */
describe('S04EquivalenceTest', () => {
  describe('everyStepKeepsTheRules', () => {
    Scene.variants<string[], string>()
      .variant('start', of(() => new start.CinemaApp()))
      .variant('step1', of(() => new step1.CinemaApp()))
      .variant('step2', of(() => new step2.CinemaApp()))
      .variant('step3', of(() => new step3.CinemaApp()))
      .expect('dwa kanały, różne miejsca', ['kasa anna A1,A2', 'web jan B1'],
        'R1 A1,A2 | R2 B1 | A1,A2,B1')
      .expect('kasa odmawia zajętego miejsca w całości', ['web jan B1', 'kasa anna A1,B1'],
        'R1 B1 | ERROR: seat taken B1 | B1')
      .expect('sklep odmawia zajętego miejsca w całości', ['kasa jan B1', 'web anna A1,B1'],
        'R1 B1 | ERROR: seat taken B1 | B1')
      .expect('miejsce spoza sali', ['kasa anna A1,E1', 'web anna A1,A4'],
        'ERROR: no such seat E1 | ERROR: no such seat A4 | ')
      .expect('limit 6 miejsc liczony przez oba kanały',
        ['kasa anna A1,A2,A3,B1', 'web anna B2,B3,C1', 'web anna B2,B3'],
        'R1 A1,A2,A3,B1 | ERROR: limit 6 seats | R3 B2,B3 | A1,A2,A3,B1,B2,B3')
      .expect('anulowanie zwalnia miejsca i limit',
        ['kasa anna A1,A2,A3,B1,B2,B3', 'anuluj R1', 'web anna A1'],
        'R1 A1,A2,A3,B1,B2,B3 | CANCELLED R1 | R2 A1 | A1')
      .expect('anulowanie nieznanej rezerwacji', ['anuluj R9'], 'ERROR: no reservation R9 | ')
      .tests();
  });
});
