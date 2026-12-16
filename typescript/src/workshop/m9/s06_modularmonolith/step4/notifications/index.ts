// Publiczne API powiadomień. Inne moduły importują tylko z tego pliku.
export { NotificationService } from './NotificationService.js';
// skrzynka nadawcza starego systemu: czyta ją test golden master
export { LegacyMailer } from './LegacyMailer.js';
