import { existsSync } from 'node:fs';

import { describe, expect, it } from 'vitest';

import { ModuleMap } from '../../../../src/workshop/m9/tools/ModuleMap.js';
import { workshopDir } from '../../support/paths.js';

/** Zdarzenie odwraca zależność: odbiorcy znają sprzedaż, a sprzedaż nie zna odbiorców. */
describe('S05DependencyTest', () => {
  const scene = (...parts: string[]): string => workshopDir('m9', 's05_domainevents', ...parts);

  it('startHasACycleBetweenSalesAndLoyalty', (context) => {
    if (existsSync(scene('start', 'events'))) {
      context.skip('start podmieniony na późniejszy krok');
      return;
    }
    expect(new ModuleMap(scene('start')).cycles()).toEqual(['loyalty <-> sales']);
  });

  it('step1HasNoCycles', () => {
    const map = new ModuleMap(scene('step1'));
    expect(map.dependencies()).toEqual(['loyalty -> sales', 'notifications -> sales', 'sales -> events']);
    expect(map.cycles()).toEqual([]);
  });

  it('outboxKeepsSalesIndependentOfItsReceivers', () => {
    // sprzedaż nie importuje już nic: skrzynka jest jej tabelą, a dostarczaniem zajmuje się events
    expect(new ModuleMap(scene('step2')).dependencies())
      .toEqual(['events -> sales', 'loyalty -> sales', 'notifications -> sales']);
    const step3 = new ModuleMap(scene('step3'));
    expect(step3.dependencies()).toEqual([
      'events -> sales', 'loyalty -> events', 'loyalty -> sales', 'notifications -> events', 'notifications -> sales',
    ]);
    expect(step3.cycles()).toEqual([]);
  });
});
