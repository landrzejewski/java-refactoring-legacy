import { describe } from 'vitest';

import type { CinemaApi } from '../../../../src/workshop/m9/s03_boundedcontexts/CinemaApi.js';
import * as start from '../../../../src/workshop/m9/s03_boundedcontexts/start/CinemaApp.js';
import * as step1 from '../../../../src/workshop/m9/s03_boundedcontexts/step1/CinemaApp.js';
import * as step2 from '../../../../src/workshop/m9/s03_boundedcontexts/step2/CinemaApp.js';
import * as step3 from '../../../../src/workshop/m9/s03_boundedcontexts/step3/CinemaApp.js';
import { Scene } from '../../support/scene.js';

function of(cinema: CinemaApi): (query: string) => string {
  return (query) => {
    const [name, screeningId = '', argument = ''] = query.split(' ');
    switch (name) {
      case 'poster':
        return cinema.poster(screeningId);
      case 'price':
        return cinema.ticketPrice(screeningId, parseInt(argument, 10));
      default:
        return cinema.settle(screeningId, argument);
    }
  };
}

/** Rozdzielenie modeli nie zmienia plakatu, ceny ani rozliczenia. */
describe('S03EquivalenceTest', () => {
  describe('everyStepBehavesTheSame', () => {
    Scene.variants<string, string>()
      .variant('start', of(new start.CinemaApp()))
      .variant('step1', of(new step1.CinemaApp()))
      .variant('step2', of(new step2.CinemaApp()))
      .variant('step3', of(new step3.CinemaApp()))
      .expect('plakat zwykłego seansu', 'poster S1', 'Diuna, Sala 1, IMAX')
      .expect('plakat pokazu z gościem', 'poster S2', 'Kraina Lodu, Sala 2, 3D, spotkanie z gościem')
      .expect('cena miejsca zwykłego', 'price S1 9', '40.00')
      .expect('cena miejsca VIP', 'price S1 10', '50.00')
      .expect('pokaz z gościem ma dopłatę', 'price S2 1', '37.00')
      .expect('pokaz z gościem, miejsce VIP', 'price S2 7', '47.00')
      .expect('pierwszy tydzień: 50% dla dystrybutora', 'settle S1 1000.00', 'Warner: Dune 500.00')
      .expect('pokaz z gościem: 50% mimo drugiego tygodnia', 'settle S2 1000.00', 'Disney: Frozen 500.00')
      .expect('polski film bez tytułu oryginalnego', 'settle S3 1000.00', 'Filmoteka: Amator 350.00')
      .tests();
  });
});
