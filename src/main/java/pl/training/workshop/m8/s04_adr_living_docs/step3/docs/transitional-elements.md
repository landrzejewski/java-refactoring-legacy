# Elementy przejściowe: ceny i powiadomienia

Aktualizowane ręcznie razem z `TransitionalElements` - test `documentMatchesRegistry` pilnuje zgodności.

| element | właściciel | warunek usunięcia |
| --- | --- | --- |
| `notification.PriceDropMailer#LEGACY_SUBJECT` | zespół Powiadomienia | filtry pocztowe klientów B2B przeniesione na nowy temat wiadomości |
| `PriceAlertsApp#wireListenersSynchronously` | zespół Cennik | kolejka zdarzeń wdrożona (ADR-0002) |
