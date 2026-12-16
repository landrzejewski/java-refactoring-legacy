/** Najprostsza szyna zdarzeń: w tym samym procesie, synchronicznie, w kolejności zapisania odbiorców. */
export class EventBus<E> {
  private readonly subscribers: Array<(event: E) => void> = [];

  subscribe(subscriber: (event: E) => void): void {
    this.subscribers.push(subscriber);
  }

  publish(event: E): void {
    this.subscribers.forEach((subscriber) => subscriber(event));
  }
}
