import { existsSync } from 'node:fs';

import { describe, expect, it } from 'vitest';

import type { TicketSaleFactory } from '../../../../src/workshop/m2/s01_testdoubles/TicketSale.js';
import { Variants } from '../../../../src/workshop/m2/s01_testdoubles/Variants.js';
import * as start from '../../../../src/workshop/m2/s01_testdoubles/start/SaleSuite.js';
import * as step1 from '../../../../src/workshop/m2/s01_testdoubles/step1/SaleSuite.js';
import * as step2 from '../../../../src/workshop/m2/s01_testdoubles/step2/SaleSuite.js';
import * as step3 from '../../../../src/workshop/m2/s01_testdoubles/step3/SaleSuite.js';
import { workshopDir } from '../../support/paths.js';

const REFACTORING = 'refaktoryzacja: cena czytana dwa razy';
const WRONG_TOTAL = 'błąd: zła kwota';
const NO_RECEIPT = 'błąd: brak potwierdzenia';
const DOUBLE_CHARGE = 'błąd: podwójne obciążenie';

function rejectedBy(suite: { run(factory: TicketSaleFactory): readonly string[] }): string[] {
  return [...Variants.all()]
    .filter(([, factory]) => suite.run(factory).length > 0)
    .map(([name]) => name);
}

/** Test testów: które wersje TicketSale zatrzymuje dany zestaw kontroli. */
describe('S01SuiteQualityTest', () => {
  it('startRejectsAHarmlessRefactoringAndMissesTheWrongAmount', (context) => {
    if (existsSync(workshopDir('m2', 's01_testdoubles', 'start', 'InMemorySaleRepository.ts'))) {
      context.skip('start podmieniony na późniejszy krok');
      return;
    }
    expect(rejectedBy(new start.SaleSuite())).toEqual([REFACTORING, NO_RECEIPT, DOUBLE_CHARGE]);
  });

  it('step1ChecksTheStoredStateAndSurvivesRefactoring', () => {
    expect(rejectedBy(new step1.SaleSuite())).toEqual([WRONG_TOTAL]);
  });

  it('step2AlsoSeesTheMissingReceipt', () => {
    expect(rejectedBy(new step2.SaleSuite())).toEqual([WRONG_TOTAL, NO_RECEIPT]);
  });

  it('step3CatchesEveryBugAndNothingElse', () => {
    expect(rejectedBy(new step3.SaleSuite())).toEqual([WRONG_TOTAL, NO_RECEIPT, DOUBLE_CHARGE]);
  });
});
