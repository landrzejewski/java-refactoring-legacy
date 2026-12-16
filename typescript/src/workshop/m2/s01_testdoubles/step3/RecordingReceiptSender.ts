import type { ReceiptSender } from '../Ports.js';

/** Spy: niczego nie wysyła, ale zapamiętuje, co miało zostać wysłane. Ocenia to test, a nie sam obiekt. */
export class RecordingReceiptSender implements ReceiptSender {
  private readonly messages: string[] = [];

  send(email: string, text: string): void {
    this.messages.push(`${email}: ${text}`);
  }

  sent(): readonly string[] {
    return [...this.messages];
  }
}
