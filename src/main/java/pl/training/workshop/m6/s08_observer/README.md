# m6/s08 – Realizacja zamówienia powiadamia trzy moduły: zastąpienie powiadomień zapisanych na sztywno Obserwatorem

**Slajdy:** 6.8 (Powiadomienia zapisane na sztywno · Wzorzec Obserwator · Zastąpienie powiadomień zapisanych na sztywno Obserwatorem · Kolejność, błędy i czas życia obserwatorów) oraz 6 („Przebieg refaktoryzacji do wzorca”)
**Technika:** Replace Hard-Coded Notifications with Observer (Kerievsky)
**Kod:** `start/OrderCompletionService.java`, `start/ShopAssembly.java` · kontrakt (nie zmieniaj): `OrderCompletion`, `Order`, `OrderRepository`, `Mailer`, `Warehouse`, `LoyaltyProgram`, konstruktor `ShopAssembly(...)` i `orderCompletion()`
**Test:** `scripts/warsztat.sh test m6/s08` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Gdy metoda sama powiadamia wszystkie zainteresowane części systemu, klasa zależy od modułów, które nie należą do jej odpowiedzialności. Każdy nowy odbiorca wymaga zmiany tej klasy, a test musi dostarczyć dublery wszystkich odbiorców. Kerievsky nazywa to powiadomieniami zapisanymi na sztywno (hard-coded notifications).

Obserwator (Observer) definiuje zależność jeden do wielu:

- **Podmiot** (Subject) przechowuje listę obserwatorów i po zdarzeniu powiadamia każdego z nich;
- **Obserwator** to interfejs z metodą powiadamiającą;
- **obserwatorzy konkretni** reagują na zdarzenie.

Interfejs należy do podmiotu, więc kierunek zależności się odwraca: poczta i magazyn zależą od interfejsu modułu zamówień (punkt 3.2). O tym, kto słucha, decyduje **korzeń kompozycji**. W modelu wypychania (push) podmiot przekazuje wszystkie dane w niezmiennym obiekcie zdarzenia. Taki obiekt łatwo testować i bezpiecznie przekazywać.

Mechanika: (1) interfejs obserwatora i zdarzenie, (2) obserwator dla pierwszego odbiorcy, rejestracja w korzeniu kompozycji, usunięcie wywołania, (3) kolejni odbiorcy **w dotychczasowej kolejności**, (4) usunięcie pól i importów.

Semantyka prostej pętli po obserwatorach jest taka jak przy wywołaniach wprost:

- kolejność rejestracji;
- ten sam wątek, przed powrotem z metody;
- **wyjątek jednego obserwatora zatrzymuje następnych**.

Kontynuowanie po błędzie, asynchroniczność albo powiadamianie po zatwierdzeniu transakcji to zmiany zachowania, wprowadzane osobno. Obserwator, którego nikt nie wyrejestruje, żyje tak długo jak podmiot (lapsed listener). Wzorzec ukrywa też przepływ sterowania: z kodu podmiotu nie wynika, co nastąpi po zdarzeniu. Przy jednym czy dwóch stałych odbiorcach wywołania wprost są czytelniejsze.

## Sytuacja

Start to kod ze slajdu 6.8:

```java
public void complete(Order order) {
    order.markCompleted();
    repository.save(order);
    mailer.send(order.customerEmail(), "Zamówienie " + order.id() + " zrealizowane");
    warehouse.release(order.reservationId());
    loyalty.addPoints(order.customerId(), order.total());
}
```

`ShopAssembly` to korzeń kompozycji, który składa serwis. Marketing chce wysyłać ankietę po realizacji, a analityka chce zliczać zrealizowane zamówienia. Dziś każdy z tych odbiorców to nowe pole, nowy parametr konstruktora i nowa linia w `complete`.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m6/s08 0 1`.

0. **Najpierw skutki i ich kolejność.** `OrderCompletionContractTest` zapisuje w `EventLog`:
   - zapis zamówienia (ze stanem w chwili zapisu);
   - mail, zwolnienie rezerwacji i punkty;
   - zachowanie przy awarii poczty i magazynu.
1. **Zdarzenie i interfejs obserwatora (`step1`).** `OrderCompleted` (rekord, model push) i `OrderCompletedListener`. Serwis dostaje listę obserwatorów z konstruktora i publikuje zdarzenie zaraz po zapisie, ale korzeń kompozycji przekazuje pustą listę. Wszystkie wywołania zostają.
   **Dlaczego:** najmniejszy element wzorca. Miejsce publikacji (po zapisie, przed starymi wywołaniami) gwarantuje, że przeniesieni odbiorcy zachowają kolejność.
2. **Poczta jako obserwator (`step2`).** `CustomerMailListener` wykonuje dokładnie to samo wywołanie. `ShopAssembly` go rejestruje, a pole `mailer` i wywołanie znikają z serwisu.
3. **Magazyn jako obserwator (`step3`).** `WarehouseReleaseListener`, zarejestrowany **za** pocztą.
4. **Lojalność jako obserwator i sprzątanie (`step4`).** `LoyaltyPointsListener`. Serwis zna już tylko repozytorium i listę obserwatorów, bez pól i importów poczty, magazynu i lojalności.
   **Dlaczego:** ankieta i analityka to nowe klasy obserwatorów i nowe linie w korzeniu kompozycji. Serwis się nie zmienia.

## Na co uważać

- **Kolejność rejestracji to kolejność skutków.** Magazyn zarejestrowany przed pocztą zmienia kolejność wywołań i to, co się stanie przy awarii. Łapie to `effectsInLegacyOrder` (próba: zamiana kolejności w `step3/ShopAssembly`).
- **Wyjątek zatrzymuje pozostałych.** Pętla z `try/catch` „żeby jeden odbiorca nie psuł reszty” brzmi rozsądnie, ale to zmiana zachowania: przy awarii poczty magazyn zwolniłby rezerwację, a klient nie dostałby wyjątku. Łapią to `mailFailureStopsRemainingListeners` i `warehouseFailureStopsLoyalty` (próba w `step4`). Taką decyzję podejmuje się osobno, z testem nowego zachowania.
- **Dane zdarzenia.** Cztery z pięciu pól rekordu to `String`. Zamiana `customerId` z `customerEmail` się skompiluje, a mail trafi na adres `C1`. Łapie to `listenersReceiveOrderData` (próba w `step2`).
- **Asynchroniczność i transakcje.** Wysyłanie zdarzeń w innym wątku albo dopiero po zatwierdzeniu transakcji to zmiana semantyki, a nie refaktoryzacja (części 8 i 9).
- **Czas życia.** Tu obserwatorów rejestruje się raz, przy starcie, w liście niezmiennej. Gdyby obserwatorzy mogli się rejestrować w trakcie działania, potrzebny byłby uchwyt wyrejestrowujący (ćwiczenie m6/ex08).
- **Ukryty przepływ.** Żeby ustalić, co się dzieje po realizacji zamówienia, trzeba teraz zajrzeć do `ShopAssembly`. Przy dwóch stałych odbiorcach wywołania wprost byłyby czytelniejsze.

## Testy

- `OrderCompletionContractTest` (abstrakcyjny) ma dwie grupy `@Nested`: skutki z ich kolejnością oraz błędy odbiorców. Hook tworzy serwis przez `ShopAssembly` danego wariantu, bo w tej scenie o rejestracji decyduje korzeń kompozycji.
- `Step4Test` ma dodatkowy test struktury: `OrderCompletionService.java` nie wspomina `Mailer`, `Warehouse` ani `LoyaltyProgram`.

## Efekt

Ankieta po realizacji to nowy obserwator i jedna linia w `ShopAssembly`. Serwis realizacji zamówienia można testować z jednym obserwatorem nagrywającym zdarzenia, bez dublerów poczty, magazynu i lojalności.

## Pytanie kontrolne

Dlaczego nie łapiemy wyjątków obserwatorów w pętli powiadamiania, skoro jeden niedziałający odbiorca blokuje pozostałych?
