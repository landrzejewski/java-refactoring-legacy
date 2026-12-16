import { isDeepStrictEqual } from 'node:util';

/** Miniaturowe asercje (stabilne): zamiast przerywać test, zbierają nazwy niespełnionych oczekiwań. */
export class Checks {
  private readonly failed: string[] = [];

  equal(name: string, expected: unknown, actual: unknown): void {
    if (!isDeepStrictEqual(actual, expected)) {
      this.failed.push(name);
    }
  }

  failures(): readonly string[] {
    return [...this.failed];
  }
}
