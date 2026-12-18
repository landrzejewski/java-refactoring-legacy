import { describe, expect, it } from 'vitest';

import { Warnings } from '../../../../src/workshop/m6/s18_collectingparameter/step3/Warnings.js';

/** Parametr zbierający ma wąskie API (tylko dopisanie i podsumowanie), a format wyniku jest w jednym miejscu. */
describe('S18SolutionTest', () => {
  it('collectingParameterOnlyAllowsAppending', () => {
    const methods = Object.getOwnPropertyNames(Warnings.prototype).filter((name) => name !== 'constructor');
    expect(new Set(methods), 'żadnego clear, remove ani dostępu do listy').toEqual(new Set(['add', 'summary']));
  });

  it('formatOfTheResultLivesInWarnings', () => {
    const warnings = new Warnings();
    expect(warnings.summary()).toBe('OK');
    warnings.add('brak e-maila');
    warnings.add('brak miejsc');
    expect(warnings.summary()).toBe('brak e-maila; brak miejsc');
  });
});
