import { readFileSync } from 'node:fs';

import { describe, expect, it } from 'vitest';

import { Database } from '../../../../src/workshop/m9/s02_tableownership/Database.js';
import { Schema } from '../../../../src/workshop/m9/s02_tableownership/step3/Schema.js';
import { ModuleMap } from '../../../../src/workshop/m9/tools/ModuleMap.js';
import { IllegalStateError } from '../../../../src/shared/errors.js';
import { workshopDir } from '../../support/paths.js';

/** Mapa dostępu do tabel: kto zna którą tabelę wspólnej bazy. */
describe('S02TableOwnershipTest', () => {
  const scene = (...parts: string[]): string => workshopDir('m9', 's02_tableownership', ...parts);

  it('startHasNoImportsBetweenModulesButSharesTables', (context) => {
    if (readFileSync(scene('start', 'sales', 'Sales.ts'), 'utf8').includes('loyalty/Loyalty.js')) {
      context.skip('start podmieniony na późniejszy krok');
      return;
    }
    const map = new ModuleMap(scene('start'));
    expect(map.dependencies()).toEqual([]);
    expect(map.tables()).toEqual([
      'loyalty: bookings, loyalty_points', 'reporting: bookings', 'sales: bookings, loyalty_points',
    ]);
  });

  it('step1LeavesOnlyTheReportReadingSomeoneElsesTable', () => {
    expect(new ModuleMap(scene('step1')).tables())
      .toEqual(['loyalty: loyalty_points', 'reporting: bookings', 'sales: bookings']);
  });

  it('sinceStep2EveryTableHasExactlyOneOwner', () => {
    for (const step of ['step2', 'step3']) {
      const map = new ModuleMap(scene(step));
      expect(map.tables(), step).toEqual(['loyalty: loyalty_points', 'sales: bookings']);
      expect(map.dependencies(), step).toEqual(['reporting -> sales', 'sales -> loyalty']);
      expect(map.cycles(), step).toEqual([]);
    }
  });

  it('step3SchemaRefusesForeignTables', () => {
    const loyalty = new Schema(new Database(), 'loyalty', 'loyalty_points');

    expect(() => loyalty.table('bookings'))
      .toThrow(new IllegalStateError('module loyalty does not own table bookings'));
  });
});
