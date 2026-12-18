# m9/s10 – Moduł lojalności przed wydzieleniem do usługi: sieć, limit czasu, ponowienie i weryfikacja w cieniu

**Slajdy:** 9.10 (Kryteria wydzielenia mikroserwisu · Koszty systemu rozproszonego)
**Technika:** gałąź w kodzie za portem (Branch by Abstraction), limit czasu i ograniczone ponowienie z kluczem idempotentności, weryfikacja w cieniu (Parallel Run), figowiec dusiciel (Strangler Fig), punkt 8.1
**Kod:** `start/ShopApp.java`, `start/loyalty/LoyaltyProgram.java` · kontrakt (nie zmieniaj): `LoyaltyPort`, `AwardResult`, `PaymentOutcome`, `Shop`, `Transport`, `TransportException`, `TransportTimeout`, `LoyaltyProtocol`, konstruktor `ShopApp(Transport)`
**Test:** `scripts/warsztat.sh test m9/s10` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Wydzielenie usługi uzasadniają potrzeby wdrożenia i działania, a nie budowy kodu.

- **Powody uzasadnione:**
  - zespoły blokują sobie nawzajem wdrożenia;
  - obszar wymaga zupełnie innej skali;
  - obszar ma odmienne wymagania bezpieczeństwa lub dostępności;
  - obszar ma inny cykl życia albo inną technologię.
- **Powody niewystarczające:**
  - „monolit jest stary”;
  - nadzieja na czytelniejszy kod;
  - chęć wypróbowania technologii;
  - za duże klasy.

Problemy z budową kodu rozwiązują granice wewnątrz monolitu (punkty 9.3–9.8). Najgorszy wynik to **rozproszony monolit**: usługi, które trzeba wdrażać razem, bo dzielą bazę albo znają swoje wewnętrzne modele.

Po wydzieleniu wszystkie **osiem błędnych założeń systemów rozproszonych** zaczyna dotyczyć komunikacji między modułami. Sieć jest zawodna, opóźnienie nie jest zerowe. Wywołanie wymaga limitu czasu i ponowień. Nie ma wspólnej transakcji, interfejs trzeba wersjonować, a żądania śledzić.

Moduł gotowy do wydzielenia ma wąski interfejs, własne dane i komunikuje się zdarzeniami. Samo wydzielenie robi się technikami części 8:

- dusiciel przenosi ruch;
- weryfikacja w cieniu porównuje wyniki;
- rozszerz i zwęź przenosi dane.

## Sytuacja

Lojalność jest już modułem gotowym do wydzielenia (efekt m9/s09):

- wąski port `LoyaltyPort` (`award`, `quote`);
- własna tabela `PointsLedger`;
- płatności nie znają implementacji.

Zespół lojalności ma inny cykl wdrożeń niż reszta sklepu i blokuje wydania. To uzasadniony powód. Start działa w procesie:

```java
public PaymentOutcome pay(String orderId, String customerId, BigDecimal total) {
    paidOrders.put(orderId, total);
    AwardResult award = loyalty.award(orderId, customerId, total);   // wywołanie metody: szybkie, zawsze dochodzi
    return new PaymentOutcome(orderId, award);
}
```

Po wydzieleniu ta sama linia staje się wywołaniem sieciowym. Może trwać 30 sekund, może się nie udać i może dotrzeć do usługi, choć odpowiedź się zgubi. Kod startowy nie jest na to przygotowany.

## Kroki

Różnicę między krokami pokazuje `scripts/warsztat.sh diff m9/s10 1 2` (0 = start).

0. **Najpierw kontrakt i symulowana sieć.** `LoyaltyExtractionContractTest` sprawdza regułę punktów i to, że moduły nie znają swoich klas. `SimulatedTransport` przesuwa fałszywy zegar o opóźnienie albo o limit czasu, więc testy nie czekają naprawdę. Umie też zgubić odpowiedź po przetworzeniu żądania. `FakeLoyaltyService` to usługa po drugiej stronie, która mówi językiem `LoyaltyProtocol`.
1. **Zdalny klient (`step1`).** `loyaltyclient/RemoteLoyaltyClient` implementuje ten sam port nad `Transport` i rozmawia z usługą tylko językiem opublikowanym. Wersja jest naiwna: działa bez limitu czasu (`Transport.NO_TIMEOUT`) i bez ponowień. `ShopApp` jeszcze go nie używa.
   **Dlaczego:** port z punktu 8.1 (gałąź w kodzie) pozwala dodać drugą implementację bez ruszania płatności. Testy naiwnej wersji pokazują błędne założenia wprost: awaria sieci przerywa operację, a wolna usługa spowalnia ją o 30 s.
2. **Limit czasu, ograniczone ponowienie i klucz (`step2`).** Każda próba ma 2 s, a prób są najwyżej trzy. Każda niesie klucz `award-<orderId>`, a usługa przetwarza dany klucz tylko raz. Po wyczerpaniu prób klient zwraca zdefiniowany wynik zastępczy `AwardResult.pendingAward()`: płatność przechodzi, punkty zostaną uzgodnione później.
   **Dlaczego:** timeout nie znaczy „nie przetworzono”. Ponowienie jest bezpieczne tylko dla operacji idempotentnej, a klucz zależny od zamówienia, nie od próby, zapewnia idempotentność. Wynik zastępczy to decyzja biznesowa o spójności ostatecznej, a nie ukryty wyjątek.
3. **Weryfikacja w cieniu i trasa dusiciela (`step3`).** `strangler/LoyaltyRouter` kieruje ruch:
   - dla klienta niezmigrowanego autorytatywny jest moduł w procesie, a usługę zdalną pytamy w cieniu zapytaniem `quote`. Rozbieżność albo brak odpowiedzi trafia do `discrepancies()`, wynik płatności się nie zmienia;
   - klienta zmigrowanego (`routeToRemote`) obsługuje usługa zdalna.

   **Dlaczego:** usługa zdalna dostaje ruch dopiero wtedy, gdy porównanie pokaże zgodność. Ruch przenosi się stopniowo, klient po kliencie, i można go cofnąć.

## Na co uważać

- **Ponowienie bez klucza albo z kluczem zależnym od próby nalicza punkty podwójnie.** Pierwsze żądanie dotarło, zgubiła się tylko odpowiedź. Wykrywają to `retryAfterLostResponseAwardsOnce`, `sameOrderSameKey` i `slowServiceIsCutOffByTimeout`.
- **Ponowienia bez limitu.** Przy awarii płatność czekałaby bez końca. `networkFailure` sprawdza dokładnie 3 wywołania, a `slowServiceIsCutOffByTimeout` łączny czas 6 s.
- **Polecenie w cieniu.** Gdyby cień wołał `award` zamiast `quote`, punkty naliczyłyby się w obu miejscach (pytania kontrolne części 7–9, „Dlaczego nie uruchamia się w cieniu kodu, który wysyła wiadomości?”). Wykrywa to `shadowDoesNotAwardRemotely`.
- **Cień, który psuje produkcję.** Awaria albo powolność usługi w cieniu nie może zmienić wyniku płatności ani wydłużyć jej ponad limit czasu. Pilnuje tego `shadowFailureDoesNotBreakPayment`.
- **Skrót do cudzych danych.** Zdalny adapter, który „dla wygody” czyta saldo z `loyalty.PointsLedger` albo używa `LoyaltyProgram`, tworzy rozproszony monolit, czyli dwie usługi na jednych danych. Wykrywa to `modulesUseNoForeignTypes`.
- **„Teraz wydzielimy, bo kod jest brzydki”.** To powód niewystarczający. Scena zakłada powód uzasadniony (blokowanie wdrożeń). Bez takiego powodu najtańszy wynik to zostawić moduł w procesie.
- **Wersjonowanie protokołu.** Klucz idempotentności doszedł jako pole opcjonalne (`-` = brak klucza). Dzięki temu stare żądania nadal działają, a to jest zmiana interfejsu z zachowaniem zgodności wstecz.

## Testy

- `LoyaltyExtractionContractTest`, `@Nested` „sklep” (wszystkie warianty):
  - reguła punktów i granica 129.99/130.00;
  - sumowanie salda;
  - brak zależności między modułami (`typeViolations(Map.of())` jest puste).
- `LoyaltyExtractionContractTest`, `@Nested` „zdalny klient”: pomijany w start (`assumeTrue`), bo klienta jeszcze nie ma. Hook `resilientClient()` rozgałęzia oczekiwania między naiwnym step1 a step2+. Testy ponowień są pomijane w step1.
- `Step3Test` dodatkowo:
  - raport rozbieżności;
  - cień bez skutków;
  - awaria w cieniu;
  - trasa dusiciela.

  We wcześniejszych krokach trasy nie było.

## Efekt

Usługę zdalną można włączać klient po kliencie, z dowodem zgodności z cienia i z ograniczonym wpływem awarii sieci na płatności. Moduł płatności przez cały czas zna tylko port.

## Pytanie kontrolne

Dlaczego odbiorca zdarzeń i usługa przyjmująca ponowienia muszą być idempotentne? Co dokładnie by się stało w `slowServiceIsCutOffByTimeout`, gdyby klucz zawierał numer próby?
