import { describe, expect, it } from 'vitest';

import { ModuleMap } from '../../../../src/workshop/m9/tools/ModuleMap.js';
import { workshopDir } from '../../support/paths.js';

/** Postęp kampanii w liczbach: kto zna czyje tabele, gdzie są cykle i jakie zależności są dozwolone na końcu. */
describe('S06ArchitectureTest', () => {
  const scene = (...parts: string[]): string => workshopDir('m9', 's06_modularmonolith', ...parts);

  it('step1HasModulesThatShareTablesAndFormACycle', () => {
    const map = new ModuleMap(scene('step1'));
    expect(map.tables()).toEqual([
      'loyalty: LOYALTY', 'repertoire: SCREENINGS', 'reporting: SCREENINGS', 'sales: BOOKINGS, LOYALTY, SCREENINGS',
    ]);
    expect(map.cycles()).toEqual(['notifications <-> sales']);
  });

  it('step2HasNoSharedTablesButStillHasTheCycle', () => {
    const map = new ModuleMap(scene('step2'));
    expect(map.tables()).toEqual([]);
    expect(map.cycles()).toEqual(['notifications <-> sales']);
  });

  it('step3RemovesTheCycleWithEvents', () => {
    const map = new ModuleMap(scene('step3'));
    expect(map.tables()).toEqual([]);
    expect(map.cycles()).toEqual([]);
  });

    it('step4AllowsOnlyTheseDependencies', () => {
    const map = new ModuleMap(scene('step4'));
    expect(map.dependencies()).toEqual([
      'loyalty -> sales',
      'notifications -> loyalty', 'notifications -> sales', 'notifications -> shared',
      'reporting -> repertoire', 'reporting -> sales', 'reporting -> shared',
      'sales -> payments', 'sales -> repertoire', 'sales -> shared',
    ]);
    expect(map.cycles()).toEqual([]);
  });

  it('step4ExposesOnlyTheModuleApi', () => {
    const map = new ModuleMap(scene('step4'));
    expect(map.foreignTypes()).toEqual([
      'loyalty uses sales.SalesEvent',
      'notifications uses loyalty.Loyalty', 'notifications uses sales.SalesEvent',
      'notifications uses shared.Formats',
      'reporting uses repertoire.ScreeningInfo', 'reporting uses repertoire.Screenings',
      'reporting uses sales.BookingService', 'reporting uses sales.SoldTickets',
      'reporting uses shared.Formats',
      'sales uses payments.LegacyPaymentGateway', 'sales uses repertoire.ScreeningInfo',
      'sales uses repertoire.Screenings', 'sales uses shared.Formats',
    ]);
    // w Javie wnętrza modułów chroni widoczność pakietowa, tutaj: zakaz importu z pominięciem index.ts
    expect(map.deepImports()).toEqual([]);
  });
});
