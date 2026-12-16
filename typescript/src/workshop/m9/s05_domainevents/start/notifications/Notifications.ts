export class Notifications {
  private readonly sent: string[] = [];

  ticketsPaid(email: string, bookingId: string): void {
    this.sent.push(`${email}: bilety ${bookingId}`);
  }

  mails(): readonly string[] {
    return [...this.sent];
  }
}
