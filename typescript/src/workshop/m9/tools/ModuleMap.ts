import { readdirSync, readFileSync } from 'node:fs';
import { dirname, join, relative, resolve, sep } from 'node:path';

interface Import {
  /** Moduł, z którego importujemy, np. "loyalty". */
  readonly module: string;
  /** Importowane nazwy, np. ["Loyalty"]. */
  readonly names: readonly string[];
  /** Ścieżka dokładnie tak, jak zapisano ją w kodzie, np. "../loyalty/index.js". */
  readonly path: string;
}

/**
 * Narzędzie modułu 9: najprostsza mapa modułów bez bibliotek. Moduł to podkatalog wariantu sceny
 * (np. step2/sales) razem z jego podkatalogami. Mapa powstaje z plików źródłowych: importy względne mówią,
 * kto od kogo zależy, a wywołania table('...') i pola LegacyDb.TABELA - kto dotyka której tabeli.
 *
 * TypeScript nie ma widoczności pakietowej: każdy export da się zaimportować z każdego miejsca. Dlatego mapa
 * sprawdza też umowę "obcy moduł wchodzi tylko przez index.ts" (deepImports).
 * W projekcie produkcyjnym pilnuje tego reguła lintera (np. import/no-restricted-paths w eslint),
 * dependency-cruiser albo osobne paczki z polem "exports" w package.json.
 */
export class ModuleMap {
  private static readonly IMPORT = new RegExp(
    String.raw`^[ \t]*(?:import|export)\s+(?:type\s+)?`
      + String.raw`(\*(?:\s*as\s+[\w$]+)?|\{[^}]*\}|[\w$]+(?:\s*,\s*(?:\{[^}]*\}|\*\s*as\s+[\w$]+))?)`
      + String.raw`\s*from\s*['"]([^'"]+)['"]`, 'gm');
  private static readonly TABLE = /\btable\(['"](\w+)['"]\)|\bLegacyDb\.([A-Z]+)\b/g;

  private readonly foreign = new Map<string, Set<string>>();
  private readonly touched = new Map<string, Set<string>>();
  private readonly deep = new Set<string>();

  /** @param variant katalog wariantu, np. .../s01_packagebymodule/step1 */
  constructor(variant: string) {
    const entries = readdirSync(variant, { withFileTypes: true });
    for (const module of sorted(entries.filter((e) => e.isDirectory()).map((e) => e.name))) {
      const types = new Set<string>();
      const tables = new Set<string>();
      this.foreign.set(module, types);
      this.touched.set(module, tables);
      for (const file of sourceFiles(join(variant, module))) {
        const source = readFileSync(file, 'utf8');
        for (const imported of ModuleMap.importsOf(variant, file, source)) {
          if (imported.module === module) {
            continue;
          }
          imported.names.forEach((name) => types.add(`${imported.module}.${name}`));
          if (imported.path !== `../${imported.module}/index.js`) {
            this.deep.add(`${relative(variant, file).split(sep).join('/')}: ${imported.path}`);
          }
        }
        for (const match of source.matchAll(ModuleMap.TABLE)) {
          tables.add((match[1] ?? match[2])!);
        }
      }
    }
  }

  /** Zależności między modułami, np. "sales -> loyalty". */
  dependencies(): string[] {
    return sorted([...this.foreign].flatMap(([module, types]) =>
      [...types].map((type) => `${module} -> ${moduleOf(type)}`)));
  }

  /** Z jakich typów innych modułów korzysta kod, np. "sales uses loyalty.Loyalty". */
  foreignTypes(): string[] {
    return [...this.foreign].flatMap(([module, types]) => sorted(types).map((type) => `${module} uses ${type}`));
  }

  /** Importy z ominięciem index.ts obcego modułu, np. "sales/Sales.ts: ../loyalty/LoyaltyRepository.js". */
  deepImports(): string[] {
    return sorted(this.deep);
  }

  /** Pary modułów, które zależą od siebie nawzajem (także pośrednio), np. "loyalty <-> sales". */
  cycles(): string[] {
    const modules = [...this.foreign.keys()];
    return sorted(modules.flatMap((a) => modules
      .filter((b) => a < b && this.reachable(a).has(b) && this.reachable(b).has(a))
      .map((b) => `${a} <-> ${b}`)));
  }

  /** Które tabele zna moduł, np. "loyalty: bookings, loyalty_points". Moduły bez tabel są pominięte. */
  tables(): string[] {
    return [...this.touched]
      .filter(([, tables]) => tables.size > 0)
      .map(([module, tables]) => `${module}: ${sorted(tables).join(', ')}`);
  }

  private reachable(from: string, visited = new Set<string>()): Set<string> {
    for (const type of this.foreign.get(from) ?? []) {
      const next = moduleOf(type);
      if (!visited.has(next)) {
        visited.add(next);
        this.reachable(next, visited);
      }
    }
    return visited;
  }

  /** Importy względne, które prowadzą do podkatalogu wariantu. Pliki z samego wariantu nie należą do modułów. */
  private static importsOf(variant: string, file: string, source: string): Import[] {
    return [...source.matchAll(ModuleMap.IMPORT)].flatMap((match) => {
      const path = match[2]!;
      if (!path.startsWith('.')) {
        return [];
      }
      const [module, ...rest] = relative(variant, resolve(dirname(file), path)).split(sep);
      return module === undefined || module === '..' || rest.length === 0
        ? []
        : [{ module, names: namesIn(match[1]!), path }];
    });
  }
}

/** Nazwy z listy importów: bez słowa type i bez aliasu po as. */
function namesIn(clause: string): string[] {
  return clause.replace(/[{}]/g, ',').split(',')
    .map((name) => name.trim().replace(/^type\s+/, '').replace(/\s*\bas\s[\s\S]*$/, ''))
    .filter((name) => name !== '');
}

function moduleOf(type: string): string {
  return type.slice(0, type.indexOf('.'));
}

function sorted(values: Iterable<string>): string[] {
  return [...new Set(values)].sort();
}

function sourceFiles(dir: string): string[] {
  return readdirSync(dir, { withFileTypes: true }).flatMap((entry) => {
    const path = join(dir, entry.name);
    if (entry.isDirectory()) {
      return sourceFiles(path);
    }
    return entry.name.endsWith('.ts') ? [path] : [];
  });
}
