/** Ktoś inny zapisał ten sam agregat po naszym odczycie. Trzeba wczytać go ponownie i spróbować jeszcze raz. */
export class ConcurrentChange extends Error {
  override name = 'ConcurrentChange';

  constructor(aggregateId: string) {
    super(`concurrent change of ${aggregateId}`);
  }
}
