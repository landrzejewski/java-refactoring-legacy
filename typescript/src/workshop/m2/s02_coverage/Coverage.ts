import { TracedRefundPolicy } from './TracedRefundPolicy.js';

/**
 * Miniaturowy licznik pokrycia (stabilny): pokazuje, co zlicza narzędzie w rodzaju c8 albo Istanbul.
 * Warunek ma dwie gałęzie, a linia jest pokryta już wtedy, gdy wykonano ją choć raz.
 */
export class Coverage {
  private readonly lines = new Set<number>();
  private readonly branches = new Set<string>();

  line(number: number): void {
    this.lines.add(number);
  }

  branch(condition: string, result: boolean): boolean {
    this.branches.add(`${condition}=${result}`);
    return result;
  }

  report(): string {
    return `linie ${this.lines.size}/${TracedRefundPolicy.LINES}`
      + `, gałęzie ${this.branches.size}/${TracedRefundPolicy.BRANCHES}`;
  }
}
