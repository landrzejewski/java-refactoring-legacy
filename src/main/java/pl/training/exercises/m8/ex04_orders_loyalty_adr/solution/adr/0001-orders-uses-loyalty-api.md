# ADR-0001: Zamówienia korzystają z lojalności tylko przez LoyaltyApi

## Status

Przyjęta (2026-12-18)

## Kontekst

`orders.OrderService` używa `loyalty.PointsLedger` i `loyalty.PointsPolicy`, czyli wnętrza modułu lojalności. Zespół Lojalność planuje nową regułę naliczania (progi, mnożniki kampanii) i przeniesienie księgi do osobnej bazy. Przy obecnych zależnościach każda z tych zmian wymaga zmiany i wdrożenia zamówień.

## Decyzja

Moduł `orders` może używać z modułu `loyalty` wyłącznie typu `loyalty.LoyaltyApi`. Naliczenie punktów za zamówienie to wywołanie `LoyaltyApi.recordPurchase`, a reguła i księga są szczegółem modułu lojalności.

Regułę sprawdza test architektury (`typeViolations` z dozwolonym `loyalty.LoyaltyApi`).

## Konsekwencje

- Korzystne: lojalność zmienia regułę i przechowywanie punktów bez zmian w zamówieniach, a zamówienia testuje się z prostym dublerem `LoyaltyApi`.
- Niekorzystne: każda nowa potrzeba zamówień wobec lojalności wymaga rozszerzenia `LoyaltyApi` przez zespół Lojalność.
- Zmiana tej reguły wymaga nowego zapisu decyzji.

## Rozważane alternatywy

- Wspólna klasa pomocnicza w module `shared`: odrzucona, bo przenosi wnętrze lojalności w miejsce, którego nikt nie jest właścicielem.
- Zdarzenie `OrderPlaced` publikowane przez zamówienia: odłożone (wymaga kolejki), możliwe w przyszłym ADR.
