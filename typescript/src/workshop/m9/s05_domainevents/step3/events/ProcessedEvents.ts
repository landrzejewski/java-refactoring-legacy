/**
 * Pamięć odbiorcy: identyfikatory zdarzeń, które już obsłużył. W bazie to tabela odbiorcy
 * zapisywana w tej samej transakcji co skutek zdarzenia.
 */
export class ProcessedEvents {
  private readonly ids = new Set<string>();

  contains(eventId: string): boolean {
    return this.ids.has(eventId);
  }

  add(eventId: string): void {
    this.ids.add(eventId);
  }
}
