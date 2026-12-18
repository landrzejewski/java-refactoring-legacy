import { readdirSync, readFileSync } from 'node:fs';
import { join, relative, sep } from 'node:path';

import { describe, expect, it } from 'vitest';

import { ModuleMap } from '../../../../src/workshop/m9/tools/ModuleMap.js';
import { workshopDir } from '../../support/paths.js';

/**
 * Mapa kontekstów sceny sprawdzana na plikach źródłowych: kto od kogo zależy (ModuleMap) i kto czyta wspólną
 * tabelę screenings (pliki, które używają ScreeningTable).
 */
describe('S03ContextMapTest', () => {
  const scene = (...parts: string[]): string => workshopDir('m9', 's03_boundedcontexts', ...parts);

  it('step1StillDependsOnTheSharedModel', () => {
    expect(new ModuleMap(scene('step1')).foreignTypes())
      .toEqual(['repertoire uses model.Screening', 'sales uses model.Screening', 'settlement uses model.Screening']);
  });

  it('step2HasIndependentModelsButEveryoneReadsTheSameTable', () => {
    expect(new ModuleMap(scene('step2')).dependencies()).toEqual([]);
    expect(tableReaders('step2')).toEqual(['repertoire/Repertoire.ts', 'sales/Sales.ts', 'settlement/Settlements.ts']);
  });

  it('step3HasOneUpstreamContextWithAPublishedLanguage', () => {
    expect(new ModuleMap(scene('step3')).foreignTypes()).toEqual([
      'sales uses repertoire.Repertoire', 'sales uses repertoire.ScreeningDetails',
      'settlement uses repertoire.Repertoire', 'settlement uses repertoire.ScreeningDetails',
    ]);
    // właściciel tabeli jest jeden: pozostali dostają od niego ScreeningDetails
    expect(tableReaders('step3')).toEqual(['repertoire/Repertoire.ts']);
  });

  /** Pliki wariantu, które czytają wspólną tabelę screenings. */
  function tableReaders(step: string): string[] {
    const variant = scene(step);
    const files = (dir: string): string[] => readdirSync(dir, { withFileTypes: true }).flatMap((entry) =>
      entry.isDirectory() ? files(join(dir, entry.name)) : entry.name.endsWith('.ts') ? [join(dir, entry.name)] : []);
    return files(variant)
      .filter((file) => readFileSync(file, 'utf8').includes('ScreeningTable.'))
      .map((file) => relative(variant, file).split(sep).join('/'))
      .sort();
  }
});
