import { readFileSync } from 'node:fs';

import { describe, expect, it } from 'vitest';

import { Coverage } from '../../../../src/workshop/m2/s02_coverage/Coverage.js';
import { Mutants } from '../../../../src/workshop/m2/s02_coverage/Mutants.js';
import type { RefundPolicy } from '../../../../src/workshop/m2/s02_coverage/RefundPolicy.js';
import { TracedRefundPolicy } from '../../../../src/workshop/m2/s02_coverage/TracedRefundPolicy.js';
import * as start from '../../../../src/workshop/m2/s02_coverage/start/RefundSuite.js';
import * as step1 from '../../../../src/workshop/m2/s02_coverage/step1/RefundSuite.js';
import * as step2 from '../../../../src/workshop/m2/s02_coverage/step2/RefundSuite.js';
import * as step3 from '../../../../src/workshop/m2/s02_coverage/step3/RefundSuite.js';
import { workshopDir } from '../../support/paths.js';

interface Suite {
  run(policy: RefundPolicy): readonly string[];
}

function quality(suite: Suite): string {
  const coverage = new Coverage();
  expect(suite.run(new TracedRefundPolicy(coverage)), 'poprawny kod musi przejść').toEqual([]);
  const mutants = [...Mutants.all().values()];
  const killed = mutants.filter((mutant) => suite.run(mutant).length > 0).length;
  return `${coverage.report()}, mutanty ${killed}/${mutants.length}`;
}

/** Ten sam kod produkcyjny, cztery zestawy testów: pokrycie kontra liczba wykrytych mutantów. */
describe('S02CoverageTest', () => {
  describe('everySuiteAcceptsTheCorrectCode', () => {
    for (const suite of [new start.RefundSuite(), new step1.RefundSuite(), new step2.RefundSuite(),
      new step3.RefundSuite()]) {
      it(quality(suite), () => {
        expect(suite.run(new TracedRefundPolicy(new Coverage()))).toEqual([]);
      });
    }
  });

  // Teza sceny: pełne pokrycie linii i ani jednego wykrytego błędu. Pomijany, gdy start ma już asercje.
  it('startCoversEveryLineAndCatchesNothing', (context) => {
    if (readFileSync(workshopDir('m2', 's02_coverage', 'start', 'RefundSuite.ts'), 'utf8').includes('checks.equal(')) {
      context.skip('start ma już asercje (późniejszy krok albo praca na żywo)');
      return;
    }
    expect(quality(new start.RefundSuite())).toBe('linie 5/5, gałęzie 2/4, mutanty 0/5');
  });

  it('step1HasFullLineCoverageAndMissesAlmostEverything', () => {
    expect(quality(new step1.RefundSuite())).toBe('linie 5/5, gałęzie 2/4, mutanty 1/5');
  });

  it('step2HasFullBranchCoverageAndStillMissesMutants', () => {
    expect(quality(new step2.RefundSuite())).toBe('linie 5/5, gałęzie 4/4, mutanty 2/5');
  });

  it('step3KillsEveryMutant', () => {
    expect(quality(new step3.RefundSuite())).toBe('linie 5/5, gałęzie 4/4, mutanty 5/5');
  });
});
