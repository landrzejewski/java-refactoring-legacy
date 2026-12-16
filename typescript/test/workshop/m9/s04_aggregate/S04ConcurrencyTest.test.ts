import { describe, expect, it } from 'vitest';

import * as step2 from '../../../../src/workshop/m9/s04_aggregate/step2/ScreeningRepository.js';
import { ConcurrentChange } from '../../../../src/workshop/m9/s04_aggregate/step3/ConcurrentChange.js';
import * as step3 from '../../../../src/workshop/m9/s04_aggregate/step3/ScreeningRepository.js';

/** Dwie osoby widzą wolne miejsce A1 w tej samej chwili. Test odtwarza przeplot krok po kroku, więc jest powtarzalny. */
describe('S04ConcurrencyTest', () => {
  it('step2LosesTheFirstReservation', () => {
    const repository = new step2.ScreeningRepository();
    const forAnna = repository.find('S1');
    const forJan = repository.find('S1');
    forAnna.occupy('anna', ['A1']);
    forJan.occupy('jan', ['A1']);

    repository.save(forAnna);
    repository.save(forJan);

    // ZASTANE: Anna dostała potwierdzenie, ale miejsce należy do Jana
    expect(repository.find('S1').customerBySeat().get('A1')).toBe('jan');
  });

  it('step3RejectsTheSecondWrite', () => {
    const repository = new step3.ScreeningRepository();
    const forAnna = repository.find('S1');
    const forJan = repository.find('S1');
    forAnna.occupy('anna', ['A1']);
    forJan.occupy('jan', ['A1']);

    repository.save(forAnna);

    expect(() => repository.save(forJan)).toThrow(ConcurrentChange);
    expect(repository.find('S1').customerBySeat().get('A1')).toBe('anna');
  });
});
