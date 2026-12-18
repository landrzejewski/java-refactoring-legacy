# ADR-0001: Cennik nie zależy od modułu powiadomień

## Status

Przyjęta (2026-12-18)

## Kontekst

`pricing.PriceService` woła wprost `notification.PriceDropMailer`. Każda zmiana sposobu powiadamiania wymaga zmiany i ponownego wdrożenia cennika. Dotyczy to nowego kanału (SMS, push), kolejki zdarzeń i przejęcia powiadomień przez zespół Komunikacja. Testy cennika potrzebują dublera poczty. Cennik ma właściciela (zespół Cennik) innego niż powiadomienia (zespół Powiadomienia).

## Decyzja

Moduł `pricing` nie zależy od modułu `notification`. Cennik ogłasza zmianę ceny zdarzeniem `PriceChanged` przez interfejs `PriceListener`, który należy do cennika. Powiadomienia implementują ten interfejs i decydują, czy zmiana jest obniżką wartą wiadomości. Zależność biegnie tylko w kierunku `notification -> pricing`.

Regułę sprawdza test architektury `PricingRules` (zależność `pricing -> notification` jest naruszeniem).

## Konsekwencje

- Korzystne: nowy kanał powiadomień nie zmienia cennika. Cennik testuje się bez poczty, a każdy zespół wdraża swój moduł niezależnie.
- Niekorzystne: kolejność i obsługa błędów słuchaczy są teraz ukryte za interfejsem. Słuchacze są wywoływani synchronicznie w wątku zmiany ceny, więc wolny słuchacz spowalnia cennik. To element przejściowy do czasu wprowadzenia kolejki zdarzeń.
- Zmiana tej reguły wymaga nowego zapisu decyzji, który zastąpi ten. Sama edycja testu nie wystarczy.

## Rozważane alternatywy

- Pozostawienie wywołania wprost z wyciszeniem reguły: odrzucone, bo problem z kontekstu zostaje.
- Kolejka zdarzeń od razu: odrzucone na teraz (koszt infrastruktury). Planowane jako ADR-0002.
- Przeniesienie wykrywania obniżki do cennika i przekazywanie gotowej decyzji: odrzucone, bo reguła „co jest warte wiadomości” należy do powiadomień.
