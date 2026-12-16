import { assertNever } from '../../../../../shared/assertNever.js';
import type { Loyalty } from '../loyalty/Loyalty.js';
import type { SalesEvent } from '../sales/SalesEvent.js';
import { Formats } from '../shared/Formats.js';
import { LegacyMailer } from './LegacyMailer.js';

/** Zamienia zdarzenia sprzedaży na maile i SMS-y. Liczbę punktów do treści maila podaje program lojalnościowy. */
export class NotificationService {
  constructor(private readonly loyalty: Loyalty) {}

  on(event: SalesEvent): void {
    switch (event.kind) {
      case 'BookingCreated':
        LegacyMailer.send(event.email, 'Rezerwacja ' + event.bookingId,
          'Film: ' + event.title + ', miejsca: ' + event.seats.join(',')
            + ', do zaplaty: ' + Formats.amount(event.total));
        break;
      case 'PaymentDeclined':
        LegacyMailer.send(event.email, 'Platnosc odrzucona', 'Rezerwacja ' + event.bookingId);
        break;
      case 'TicketsPaid':
        LegacyMailer.send(event.email, 'Bilety ' + event.bookingId, 'Oplacono ' + Formats.amount(event.total)
          + ', punkty: +' + this.loyalty.pointsFor(event.ticketsSum));
        if (event.phone !== null) {
          LegacyMailer.sms(event.phone, 'CineLegacy: bilety ' + event.bookingId + ' oplacone');
        }
        break;
      case 'BookingExpired':
        LegacyMailer.send(event.email, 'Rezerwacja wygasla', event.bookingId);
        break;
      case 'BookingCancelled':
        LegacyMailer.send(event.email, 'Anulowano ' + event.bookingId, 'Zwrot: ' + Formats.amount(event.refund));
        break;
      default:
        assertNever(event);
    }
  }
}
