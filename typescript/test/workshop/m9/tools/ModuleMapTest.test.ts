import { mkdirSync, mkdtempSync, rmSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { dirname, join } from 'node:path';

import { afterEach, beforeEach, describe, expect, it } from 'vitest';

import { ModuleMap } from '../../../../src/workshop/m9/tools/ModuleMap.js';

/** Test samego narzędzia na stałej próbce kodu. */
describe('ModuleMapTest', () => {
  let dir = '';

  beforeEach(() => {
    dir = mkdtempSync(join(tmpdir(), 'module-map-'));
  });

  afterEach(() => {
    rmSync(dir, { recursive: true, force: true });
  });

  function write(file: string, source: string): void {
    const path = join(dir, 'step1', ...file.split('/'));
    mkdirSync(dirname(path), { recursive: true });
    writeFileSync(path, source);
  }

  it('findsDependenciesCyclesAndTables', () => {
    write('sales/Sales.ts', `import { readFileSync } from 'node:fs';
import { Loyalty } from '../loyalty/Loyalty.js';
import { Sale } from './Sale.js';
class Sales { pay() { db.table('bookings'); db.table('loyalty_points'); } }
`);
    write('loyalty/Loyalty.ts', `import type { Sales } from '../sales/Sales.js';
class Loyalty { award() { db.table('loyalty_points'); LegacyDb.BOOKINGS.size; } }
`);
    write('reports/Reports.ts', `import type { Sales } from '../sales/Sales.js';
class Reports { }
`);

    const map = new ModuleMap(join(dir, 'step1'));

    expect(map.dependencies()).toEqual(['loyalty -> sales', 'reports -> sales', 'sales -> loyalty']);
    expect(map.cycles()).toEqual(['loyalty <-> sales']);
    expect(map.foreignTypes())
      .toEqual(['loyalty uses sales.Sales', 'reports uses sales.Sales', 'sales uses loyalty.Loyalty']);
    expect(map.tables()).toEqual(['loyalty: BOOKINGS, loyalty_points', 'sales: bookings, loyalty_points']);
  });

  it('readsEveryFormOfNamedImportAlsoWithWindowsLineEndings', () => {
    write('sales/internal/Sale.ts', [
      'import {',
      '  Loyalty,',
      '  type Points as LoyaltyPoints,',
      "} from '../../loyalty/index.js';",
      "import * as repertoire from '../../repertoire/index.js';",
      "import { Schema } from '../../Schema.js';",
      "import { Money } from '../../../../../shared/Money.js';",
      "export type { Offer } from '../../repertoire/Offer.js';",
      "export * from '../SaleId.js';",
      '',
    ].join('\r\n'));

    const map = new ModuleMap(join(dir, 'step1'));

    expect(map.foreignTypes()).toEqual([
      'sales uses loyalty.Loyalty', 'sales uses loyalty.Points',
      'sales uses repertoire.*', 'sales uses repertoire.Offer',
    ]);
  });

  it('reportsImportsThatBypassTheModuleIndex', () => {
    write('sales/Sales.ts', `import { Loyalty } from '../loyalty/index.js';
import { LoyaltyRepository } from '../loyalty/internal/LoyaltyRepository.js';
import { SaleRepository } from './internal/SaleRepository.js';
`);

    expect(new ModuleMap(join(dir, 'step1')).deepImports())
      .toEqual(['sales/Sales.ts: ../loyalty/internal/LoyaltyRepository.js']);
  });
});
