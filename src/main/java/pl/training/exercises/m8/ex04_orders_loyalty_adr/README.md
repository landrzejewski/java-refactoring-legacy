# m8/ex04 – Zamówienia sięgają do wnętrza lojalności, a dokument tras kłamie

**Do sceny:** m8/s04 · **Slajdy:** 8.4 (Zapis decyzji architektonicznej (ADR) · Zapis decyzji (ADR) i testy architektury · Dokumentacja żywa)
**Technika:** ADR (Nygard), test architektury / fitness function, dokumentacja żywa sprawdzana testem
**Kod:** `start/orders/OrderService.java`, `start/Routes.java`, `start/docs/routes.md` · kontrakt (nie zmieniaj): `Shop`, `ApiRoute`, `ShopModules.create()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m8.ex04_orders_loyalty_adr.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Są dwa problemy.

1. `orders.OrderService` używa `loyalty.PointsLedger` i `loyalty.PointsPolicy`, czyli wnętrza modułu lojalności, choć istnieje opublikowany `loyalty.LoyaltyApi`. Zespół Lojalność chce zmienić regułę naliczania i miejsce przechowywania punktów, ale każda zmiana psuje zamówienia.
2. W korzeniu wariantu jest tabela tras migracji API z m8/s01b (`Routes.ALL`) i ręczny dokument `docs/routes.md`. Dokument się rozjechał: nie zna trasy `cancelOrder` i podaje złą obsługę `orderStatus`.

## Zadanie

1. Zapisz decyzję `adr/0001-orders-uses-loyalty-api.md` w katalogu wariantu. Ma mieć tytuł, status „Przyjęta”, kontekst, decyzję, konsekwencje (także niekorzystne) i rozważane alternatywy.
2. Napisz test architektury: z modułu `loyalty` moduł `orders` może używać tylko `loyalty.LoyaltyApi` (`SourceDependencies.typeViolations`). Dodaj samotest na podrzuconym naruszeniu w `@TempDir`.
3. Napraw kod tak, żeby test przeszedł bez zmiany zachowania.
4. Napisz test, który porównuje tabelę w `docs/routes.md` z `Routes.ALL`, i popraw dokument.

## Kroki

1. **ADR.**
   **Dlaczego:** test powie, *że* `orders` nie może używać `PointsLedger`, a ADR powie *dlaczego*. Bez tego ktoś dopisze wyjątek do testu.
2. **Test architektury, który pada na start.** Najpierw zobacz czerwony wynik `orders uses loyalty.PointsLedger` i `orders uses loyalty.PointsPolicy`.
   **Dlaczego:** test, który od początku jest zielony, może niczego nie sprawdzać. Samotest pokazuje, że reguła wykrywa naruszenie.
3. **`OrderService` dostaje `LoyaltyApi`** i woła `recordPurchase`.
   **Dlaczego:** zależność od opublikowanego interfejsu pozwala lojalności zmieniać swoje wnętrze.
4. **Test dokumentu tras, potem poprawka dokumentu.**
   **Dlaczego:** dokument bieżący bez testu rozjeżdża się z kodem po cichu. Z testem rozjazd kończy się czerwonym buildem.

## Na co uważać

- **„Naprawa” przez rozszerzenie listy dozwolonych typów** o `loyalty.PointsLedger`. Test przejdzie, ale decyzja z ADR zostanie złamana. Zmiana reguły to nowy ADR.
- **Podwójne naliczanie po przepięciu.** Jeśli zamówienia wywołają `recordPurchase`, a w kodzie zostanie stare `ledger.add`, punkty się podwoją. Łapie to `orderAddsPoints`.
- **Dokument porównywany tylko w jedną stronę.** Test musi wykrywać i brakujące trasy, i trasy, których już nie ma (porównanie zbiorów).
- **Trasa bez właściciela albo warunku usunięcia.** Łapie to `routesHaveOwnerAndRemovalCondition`.

## Gotowe, gdy

- `StartTest` przechodzi na twoim kodzie (zachowanie bez zmian).
- Twój test architektury jest zielony, a samotest wykrywa podrzucone naruszenie.
- `docs/routes.md` zgadza się z `Routes.ALL`, a test pada po usunięciu dowolnego wiersza.

## Rozwiązanie

Rozwiązanie jest w katalogu `solution/`, a testy w `SolutionTest`. Zwróć uwagę na dwie rzeczy:

- `ShopModules` składa lojalność raz i przekazuje ten sam `LoyaltyApi` zamówieniom i fasadzie.
- Następny krok dokumentacji żywej to generowanie `docs/routes.md` z `Routes.ALL`, jak w m8/s04 `step4`.
