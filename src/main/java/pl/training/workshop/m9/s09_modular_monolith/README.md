# m9/s09 – Wydzielenie modułu lojalności z ShopLegacy: pakiety, dane, komunikacja, ochrona granic

**Slajdy:** 9.9 (Plan podziału systemu · Kolejność etapów podziału systemu · Zasady podziału działającego systemu)
**Technika:** wycinek pionowy (vertical slice) przez cztery etapy podziału; fasada delegująca, właściciel tabeli, zdarzenia dziedzinowe, test architektury z zapadką (punkty 8.1, 8.5, 9.3, 9.6, 9.8)
**Kod:** `start/ShopManager.java`, `start/LoyaltyService.java` · kontrakt (nie zmieniaj): `ShopOperations`, konstruktor `ShopManager(Clock)` i `ShopManager.resetAll()`
**Test:** `scripts/warsztat.sh test m9/s09` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Plan podziału ma sześć kroków:

1. zabezpiecz zachowanie testami charakteryzującymi;
2. sporządź mapę zależności: klasy, dostęp do tabel, pliki zmieniane razem;
3. zaproponuj granice według obszarów biznesu i sprawdź je na ostatnich dużych zmianach;
4. wybierz jeden moduł: często zmieniany, z małą liczbą powiązań, nie najbardziej krytyczny;
5. przeprowadź go przez wszystkie etapy;
6. powtórz dla następnego modułu albo zakończ.

Jeden moduł przeprowadzony w całości, od interfejsu do danych, to **wycinek pionowy**. Porządkowanie jednej warstwy w całym systemie (wycinek poziomy) przez miesiące nie daje widocznej korzyści i trudno je przerwać.

Etapy mają ustaloną kolejność: **pakiety → dane → komunikacja → ochrona granic**.

- Przeniesienie do pakietów jest tanie i ujawnia prawdziwe zależności.
- Właściciel danych musi być znany przed zdarzeniami, bo dopiero wtedy wiadomo, kto publikuje informację o zmianie.
- Ochrona granic na końcu utrwala osiągnięty stan.

Po każdym etapie testy charakteryzujące dają wynik identyczny ze starym systemem. Praca idzie w głównej gałęzi małymi krokami, a test architektury z zapadką blokuje tylko nowe naruszenia. Przenoszenie kodu i zmiana zachowania to osobne kroki. Wspólny pakiet `common` ma być mały i bez reguł biznesowych. Każda granica ma właściciela, inaczej staje się konwencją.

## Sytuacja

Start to ShopLegacy po rozbiciu klasy-Boga na klasy (jak po scenie m7/s10), ale bez granic. Wszystkie klasy leżą w jednym pakiecie, są publiczne i dzielą statyczną bazę `LegacyDb`. Program lojalnościowy trzyma punkty w kolumnie tabeli klientów i sam czyta tabelę zamówień:

```java
public int awardPoints(String orderId) {
    Object[] o = LegacyDb.ORDERS.get(orderId);              // cudza tabela
    Object[] c = LegacyDb.CUSTOMERS.get((String) o[1]);     // cudza tabela
    int points = pointsFor(c, (double) o[4]);
    c[6] = (int) c[6] + points;                             // punkty jako kolumna klienta
    return points;
}
```

`OrderService.pay` woła `loyalty.awardPoints(orderId)`, a `ReturnService` woła `loyalty.revokePoints(...)`. Z `LoyaltyService` korzystają też klienci spoza repozytorium (infolinia pyta o saldo). Dział lojalności chce zmieniać reguły punktów bez uzgadniania tego z zespołem zamówień, ale dziś każda zmiana tabeli klientów albo zamówień może zepsuć punkty.

Wybór modułu według slajdu: lojalność zmienia się często, ma mało powiązań (tylko płatność i zwrot) i nie jest krytyczna dla przyjmowania zamówień.

## Kroki

Różnicę między krokami pokazuje `scripts/warsztat.sh diff m9/s09 1 2` (0 = start).

0. **Najpierw testy charakteryzujące i mapa.** `ModularMonolithContractTest.oneDayOfShopMatchesGoldenMaster` to jeden dzień sklepu porównywany z plikiem `m9-s09-shop-day.txt`: złożenie, płatność, wysyłka, anulowanie, zwroty, faktury, punkty, poczta, bramka i raport. Hooki `expectedCycles` i `expectedLoyaltyDependencies` to mapa zależności lojalności w każdym kroku. Przeczytaj je przed pierwszym ruchem.
1. **Pakiety (`step1`).** Klasy trafiają bez zmian treści do pakietów `catalog`, `customers`, `orders`, `loyalty`, `invoicing`, `reporting`. `LegacyDb`, poczta i bramka trafiają do `common`. Treść `LoyaltyService` przechodzi do `loyalty/LoyaltyProgram`. Kod sklepu woła już moduł, a stara publiczna `LoyaltyService` zostaje jako fasada delegująca `points` dla klientów zewnętrznych.
   **Dlaczego:** przeniesienie jest tanie i łatwe do przejrzenia („nic poza położeniem się nie zmieniło”). Importy pokazują teraz, że `loyalty` używa `common.LegacyDb`, czyli czyta cudze tabele. Cyklu z zamówieniami jeszcze nie widać, bo jest ukryty w bazie.
2. **Dane (`step2`).** Punkty przechodzą z kolumny `CUSTOMERS[6]` do tabeli modułu `loyalty/PointsLedger`, z kluczem będącym samym identyfikatorem klienta. Lojalność przestaje czytać wspólną bazę. Dane zamówienia dostaje od właściciela (`OrderService.customerOf/totalOf`), a liczbę zamówień klienta od `CustomerService.ordersCount`.
   **Dlaczego:** każda tabela ma jednego właściciela, a sprzężenie przez bazę zamienia się na zależność w kodzie. Zależność staje się widoczna: test pokazuje cykl `loyalty <-> orders`. Ten cykl istniał od początku, tylko w tabelach. Widać go nawet w składaniu obiektów, bo zamówienia trzeba dołączyć do lojalności setterem `connect`.
3. **Komunikacja (`step3`).** `OrderService.pay` publikuje `OrderPaid(orderId, customerId, total)`, a `ReturnService` publikuje `ItemReturned(orderId, customerId, refund)`, oba na synchronicznej szynie `common/DomainEvents`. Lojalność rejestruje prywatnych odbiorców w konstruktorze. Zamówienia nie importują już lojalności, a pomocnicze `customerOf/totalOf` znikają.
   **Dlaczego:** zdarzenie niesie dane potrzebne odbiorcy, więc lojalność nie pyta zamówień z powrotem. Zależność ma jeden kierunek i cykl znika. Zdarzenie jest publikowane w tym samym miejscu, w którym było wywołanie, więc kolejność skutków się nie zmienia.
4. **Ochrona granic (`step4`).** `PointsLedger` staje się pakietowy, a fasada `LoyaltyService` jest oznaczona `@Deprecated` z właścicielem i warunkiem usunięcia. `Step4Test` dostaje test listy dozwolonych typów z zapadką. Stan bazowy wymienia pięć naruszeń w modułach, których jeszcze nie wydzielono: każdy z nich używa `common.LegacyDb`.
   **Dlaczego:** granica pilnowana tylko dyscypliną pęka przy pierwszym pilnym zadaniu. Zapadka nie wymaga naprawy całego systemu naraz. Blokuje nowe skróty przez granice i wymusza usuwanie wpisów, które przestały być prawdziwe.

## Na co uważać

- **Kolejność publikacji zdarzenia.** Punkty liczy się według liczby zamówień klienta *sprzed* płatności. Gdyby `OrderPaid` opublikować na końcu `pay`, po `c[5]++`, klientka z dziewięcioma zamówieniami dostałaby podwójne punkty już za dziesiąte. Taki ruch wykrywają `regularCustomerThresholdCountsOrdersBeforePayment` i golden master.
- **Przeniesienie z poprawką to dwie zmiany.** Golden master utrwala defekty ShopLegacy: anulowanie nie odbiera punktów, a zwrot liczy punkty od ceny katalogowej. Poprawka „przy okazji” zmieni plik wzorcowy. To osobna decyzja właściciela reguły, osobny test i osobny commit (slajd 9.9).
- **„Wspólna reguła do common”.** Pokusa jest taka: reguła punktów jest potrzebna przy płatności i zwrocie, więc `PointsPolicy` trafia do `common`. Reguła ma jednak właściciela, więc zostaje w `loyalty`. Taki ruch wykrywa `commonHasNoBusinessRules` (heurystyka nazw).
- **Zdarzenia przed danymi.** Gdyby od razu zastąpić wywołanie zdarzeniem, a lojalność dalej czytała `LegacyDb.ORDERS`, test architektury nie pokazałby cyklu, ale sprzężenie przez bazę by zostało. Dlatego etap danych jest przed komunikacją.
- **Synchroniczne zdarzenia nie usuwają sprzężenia czasowego.** Wyjątek lojalności nadal przerwie płatność. Skrzynkę nadawczą i idempotentnych odbiorców pokazuje m9/s08.
- **Fasada to element przejściowy.** Bez właściciela i warunku usunięcia zostanie na zawsze. W step1 fasada zachowuje tylko `points`, bo `awardPoints` i `revokePoints` nie miały klientów poza sklepem. Przed takim cięciem trzeba to sprawdzić, także w konfiguracji i refleksji (lista kontrolna części 10).
- **Uproszczenia względem `legacy/ShopManager`.** Mail o płatności nie zawiera liczby punktów, a `points` dla nieznanego klienta zwraca od step2 zero zamiast rzucać `NullPointerException`. Golden master tego nie sprawdza.

## Testy

- `ModularMonolithContractTest` (abstrakcyjny, wszystkie warianty):
  - golden master jednego dnia sklepu (jeden plik dla pięciu wariantów);
  - próg stałego klienta (pułapka kolejności zdarzenia);
  - stara publiczna `LoyaltyService` istnieje;
  - mapa zależności: cykle, typy używane przez `loyalty`, brak reguł w `common`.
- Hooki mapy zależności:

  | krok | `expectedCycles` | `expectedLoyaltyDependencies` |
  | --- | --- | --- |
  | start | – | – (brak modułów) |
  | step1 | – (cykl ukryty w bazie) | `common.LegacyDb` |
  | step2 | `loyalty <-> orders` | `customers.CustomerService`, `orders.OrderService` |
  | step3, step4 | – | `common.DomainEvents`, `customers.CustomerService`, `orders.OrderPaid`, `orders.ItemReturned` |

- `Step4Test` dodatkowo:
  - lista dozwolonych typów z zapadką (`Ratchet`);
  - `PointsLedger` nie jest publiczny;
  - dwa samotesty reguły na kopii wariantu w `@TempDir`: podrzucona nowa zależność pada, a naprawione naruszenie bez skrócenia stanu bazowego też pada (stan bazowy tylko maleje).

## Efekt

Lojalność ma własne dane, jeden kierunek zależności i chronioną granicę. Zmiana reguły punktów dotyka jednego modułu. Następny moduł, np. powiadomienia, przechodzi te same etapy, a jego wydzielenie skraca stan bazowy o jeden wpis.

## Pytanie kontrolne

Czy brak wspólnych importów oznacza, że moduły są niezależne? Co pokazuje step1 tej sceny, a co dopiero step2?
