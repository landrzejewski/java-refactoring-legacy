import { existsSync } from 'node:fs';

import { describe, expect, it } from 'vitest';

import * as loyalty from '../../../../src/workshop/m9/s01_packagebymodule/step3/loyalty/index.js';
import * as repertoire from '../../../../src/workshop/m9/s01_packagebymodule/step3/repertoire/index.js';
import * as sales from '../../../../src/workshop/m9/s01_packagebymodule/step3/sales/index.js';
import { ModuleMap } from '../../../../src/workshop/m9/tools/ModuleMap.js';
import { workshopDir } from '../../support/paths.js';

/** Co naprawdę zmieniają kroki: nie wynik, tylko to, kto od kogo i od czego zależy. */
describe('S01ArchitectureTest', () => {
  const scene = (...parts: string[]): string => workshopDir('m9', 's01_packagebymodule', ...parts);

  it('startShowsLayersInsteadOfBusinessAreas', (context) => {
    if (!existsSync(scene('start', 'service'))) {
      context.skip('start podmieniony na późniejszy krok');
      return;
    }
    expect(new ModuleMap(scene('start')).dependencies())
      .toEqual(['repository -> model', 'service -> model', 'service -> repository']);
  });

  it('step1RevealsThatSalesReachesIntoRepositoriesOfOtherModules', () => {
    expect(new ModuleMap(scene('step1')).foreignTypes()).toEqual([
      'sales uses loyalty.LoyaltyRepository',
      'sales uses repertoire.Screening',
      'sales uses repertoire.ScreeningRepository',
    ]);
  });

  it('step2AndStep3UseOnlyPublishedTypes', () => {
    for (const step of ['step2', 'step3']) {
      const map = new ModuleMap(scene(step));
      expect(map.foreignTypes(), step).toEqual([
        'sales uses loyalty.Loyalty',
        'sales uses repertoire.Repertoire',
        'sales uses repertoire.ScreeningOffer',
      ]);
      expect(map.cycles(), step).toEqual([]);
    }
  });

  /**
   * Odpowiednik widoczności pakietowej z Javy: sąsiedzi wchodzą tylko przez index.ts, a index.ts
   * nie eksportuje repozytoriów. W kroku 2 nic nie broni importu dowolnego pliku.
   */
  it('step3HidesRepositoriesFromOtherModules', () => {
    expect(new ModuleMap(scene('step2')).deepImports()).toEqual([
      'sales/Sales.ts: ../loyalty/Loyalty.js',
      'sales/Sales.ts: ../repertoire/Repertoire.js',
      'sales/Sales.ts: ../repertoire/ScreeningOffer.js',
    ]);
    expect(new ModuleMap(scene('step3')).deepImports()).toEqual([]);
    expect([loyalty, repertoire, sales].flatMap((module) => Object.keys(module)))
      .toEqual(['Loyalty', 'Repertoire', 'Sales']);
  });
});
