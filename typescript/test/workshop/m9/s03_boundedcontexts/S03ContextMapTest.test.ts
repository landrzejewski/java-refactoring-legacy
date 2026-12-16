import { describe, expect, it } from 'vitest';

import { ModuleMap } from '../../../../src/workshop/m9/tools/ModuleMap.js';
import { workshopDir } from '../../support/paths.js';

/** Mapa kontekstów sceny sprawdzana na plikach źródłowych. */
describe('S03ContextMapTest', () => {
  const scene = (...parts: string[]): string => workshopDir('m9', 's03_boundedcontexts', ...parts);

  it('step1StillDependsOnTheSharedModel', () => {
    expect(new ModuleMap(scene('step1')).foreignTypes())
      .toEqual(['repertoire uses model.Screening', 'sales uses model.Screening', 'settlement uses model.Screening']);
  });

  it('step2HasIndependentModelsButEveryoneReadsTheSameTable', () => {
    expect(new ModuleMap(scene('step2')).dependencies()).toEqual([]);
  });

  it('step3HasOneUpstreamContextWithAPublishedLanguage', () => {
    expect(new ModuleMap(scene('step3')).foreignTypes()).toEqual([
      'sales uses repertoire.Repertoire', 'sales uses repertoire.ScreeningDetails',
      'settlement uses repertoire.Repertoire', 'settlement uses repertoire.ScreeningDetails',
    ]);
  });
});
