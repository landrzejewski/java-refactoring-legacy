import { readdirSync, readFileSync } from 'node:fs';

import { describe, expect, it } from 'vitest';

import { workshopDir } from '../../support/paths.js';

/** Importy pliku sceny, które łamią regułę zależności: adaptery albo mechanizmy (RowStore, Outbox). */
function forbiddenImports(step: string, file: string): string[] {
  const source = readFileSync(workshopDir('m3', 's12_cleanarchitecture', step, file), 'utf8');
  return [...source.matchAll(/^import .* from '([^']+)';$/gm)]
    .map((m) => m[1] ?? '')
    .filter((path) => path.includes('/adapter/') || path.endsWith('/RowStore.js') || path.endsWith('/Outbox.js'));
}

function forbiddenImportsInApp(step: string): string[] {
  return readdirSync(workshopDir('m3', 's12_cleanarchitecture', step, 'app'))
    .filter((file) => file.endsWith('.ts'))
    .sort()
    .flatMap((file) => forbiddenImports(step, `app/${file}`).map((path) => `${file}: ${path}`));
}

/**
 * Reguła zależności (slajd 3.4): kod przypadku użycia nie importuje adapterów ani mechanizmów
 * świata zewnętrznego (RowStore, Outbox). Granica, której nikt nie sprawdza, z czasem przestaje
 * obowiązywać, dlatego sprawdzamy importy plików źródłowych (także import type).
 * Krok 1 jest punktem odniesienia, kroki 3 i 4 sprawdzamy dla całego katalogu app.
 * Bez start - ten jest edytowany na żywo.
 */
describe('S12DependencyRuleTest', () => {
  it('step1UseCaseStillImportsTheMechanisms', () => {
    expect(forbiddenImports('step1', 'BookSeats.ts')).toEqual(['../Outbox.js', '../RowStore.js']);
  });

  it('fromStep2UseCaseDependsOnlyOnItsOwnPorts', () => {
    expect(forbiddenImports('step2', 'BookSeats.ts')).toEqual([]);
  });

  it('step3AndStep4AppImportsNeitherAdaptersNorMechanisms', () => {
    expect(forbiddenImportsInApp('step3')).toEqual([]);
    expect(forbiddenImportsInApp('step4')).toEqual([]);
  });
});
