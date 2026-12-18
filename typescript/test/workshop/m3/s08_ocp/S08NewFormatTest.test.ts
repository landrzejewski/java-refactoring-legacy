import { readFileSync } from 'node:fs';

import { describe, expect, it } from 'vitest';

import { IllegalArgumentError } from '../../../../src/shared/errors.js';
import * as step2 from '../../../../src/workshop/m3/s08_ocp/step2/ScreeningOffer.js';
import * as step3 from '../../../../src/workshop/m3/s08_ocp/step3/ScreeningOffer.js';
import { workshopDir } from '../../support/paths.js';

function screeningOfferSource(step: string): string {
  return readFileSync(workshopDir('m3', 's08_ocp', step, 'ScreeningOffer.ts'), 'utf8');
}

/**
 * Nowy format 4DX to zmiana zachowania, więc bez start (edytowanego na żywo):
 * w kroku 2 nieznany, w kroku 3 obsłużony. Teza OCP ma dwie połowy i obie sprawdzamy:
 * "otwarta" - 4DX działa; "zamknięta" - plik ScreeningOffer z kroku 3 jest identyczny
 * jak w kroku 2, czyli rozszerzenie nie dotknęło stabilnej części.
 */
describe('S08NewFormatTest', () => {
  it('step2DoesNotKnow4dxYet', () => {
    expect(() => new step2.ScreeningOffer().price('4DX', false)).toThrow(IllegalArgumentError);
  });

  it('step3Prices4dxWithGlasses', () => {
    const offer = new step3.ScreeningOffer();
    expect(offer.price('4DX', false).toFixed(2)).toBe('48.00');
    expect(offer.price('4DX', true).toFixed(2)).toBe('45.00');
    expect(offer.label('4DX')).toBe('4DX - ruchome fotele');
  });

  it('step3Adds4dxWithoutTouchingScreeningOffer', () => {
    expect(screeningOfferSource('step3'),
      '4DX ma byc dopisany tylko w Format - ScreeningOffer nie moze zmienic sie ani o znak')
      .toBe(screeningOfferSource('step2'));
  });
});
