import { describe } from 'vitest';

import { LocalDateTime, systemClock } from '../../../../src/workshop/shared/time.js';
import { Scene } from '../../support/scene.js';
import type { CinemaUnderTest } from './CinemaUnderTest.js';
import * as start from './start/Driver.js';
import * as step1 from './step1/Driver.js';
import * as step2 from './step2/Driver.js';
import * as step3 from './step3/Driver.js';
import * as step4 from './step4/Driver.js';

/**
 * Uzupełnienie golden mastera: ścieżki statusów, których "jeden dzień kina" nie odwiedza.
 * Krok 3 zamienia każdy odczyt b[7] na booking.status, więc pomyłka w gałęzi
 * "already used", "cancelled" albo w anulowaniu nieopłaconej rezerwacji musi być widoczna.
 */
const EXPECTED = 'book: B1 B2\n'
  + 'use b1: OK\n'
  + 'pay b1 used: ERROR: already used\n'
  + 'cancel b1 used: ERROR: cannot cancel\n'
  + 'cancel b2 new: REFUND 0.00\n'
  + 'pay b2 cancelled: ERROR: cancelled\n'
  + 'use b2 cancelled: ERROR: not paid\n'
  + 'no booking: ERROR: no booking | ERROR: no booking | ERROR: no booking\n'
  + 'free S1: 119\n'
  + 'MAIL to=anna@kino.pl subject=Rezerwacja B1 body=Film: Diuna, miejsca: A1, do zaplaty: 40.00\n'
  + 'MAIL to=jan@kino.pl subject=Rezerwacja B2 body=Film: Diuna, miejsca: B1, do zaplaty: 40.00\n'
  + 'MAIL to=anna@kino.pl subject=Bilety B1 body=Oplacono 40.00, punkty: +4\n'
  + 'MAIL to=jan@kino.pl subject=Anulowano B2 body=Zwrot: 0.00\n'
  + 'CHARGED 4111111111111111 40.00\n';

function run(cinema: CinemaUnderTest): string {
  cinema.reset();
  const log: string[] = [];
  cinema.clock(() => LocalDateTime.of(2026, 3, 9, 9, 0));
  try {
    cinema.addScreening('S1', 'Diuna', 3, LocalDateTime.of(2026, 3, 10, 20, 0), 12, 10, 10);
    const b1 = cinema.book('S1', 'anna@kino.pl', null, ['A1'], ['N'], false, false);
    const b2 = cinema.book('S1', 'jan@kino.pl', null, ['B1'], ['N'], false, false);
    log.push(`book: ${b1} ${b2}`);
    cinema.pay(b1, '4111111111111111');
    log.push('use b1: ' + cinema.use(b1));
    log.push('pay b1 used: ' + cinema.pay(b1, '4111111111111111'));
    log.push('cancel b1 used: ' + cinema.cancel(b1));
    log.push('cancel b2 new: ' + cinema.cancel(b2));
    log.push('pay b2 cancelled: ' + cinema.pay(b2, '4111111111111111'));
    log.push('use b2 cancelled: ' + cinema.use(b2));
    log.push('no booking: ' + cinema.pay('B9', '4111111111111111') + ' | ' + cinema.cancel('B9')
      + ' | ' + cinema.use('B9'));
    log.push('free S1: ' + cinema.freeSeats('S1').length);
    log.push(...cinema.sentMessages());
    log.push(...cinema.gatewayOperations());
    return log.join('\n') + '\n';
  } finally {
    cinema.clock(() => systemClock.now());
    cinema.reset();
  }
}

describe('S13StatusPathsTest', () => {
  describe('everyStepKeepsTheRareStatusPaths', () => {
    Scene.variants<string, string>()
      .variant('start', () => run(new start.Driver()))
      .variant('step1', () => run(new step1.Driver()))
      .variant('step2', () => run(new step2.Driver()))
      .variant('step3', () => run(new step3.Driver()))
      .variant('step4', () => run(new step4.Driver()))
      .expect('wykorzystana, anulowana i nieznana rezerwacja', '2026-03-09', EXPECTED)
      .tests();
  });
});
