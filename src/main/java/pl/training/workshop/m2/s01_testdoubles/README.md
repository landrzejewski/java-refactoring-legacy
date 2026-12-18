# Moduł 2, scena s01. Obiekty zastępcze - stub, fake, spy i mock

**Technika:** dobór roli obiektu zastępczego, weryfikacja stanu zamiast weryfikacji zachowania · **Slajd:** 2.5
**Kod:** `start/SaleSuite.java` (zestaw testów), `TicketSale.java` (kod produkcyjny) · **Test:** `scripts/warsztat.sh test m2/s01` (albo ⌃R w IntelliJ na `S01SuiteQualityTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/02-testy-jako-siatka-bezpieczenstwa.md`, sekcja „Scena s01”

## Teoria

Obiekt zastępczy (test double) zajmuje w teście miejsce prawdziwego współpracownika: bazy, bramki płatności, serwera poczty. Gerard Meszaros opisuje kilka ról. **Stub** zwraca ustalone odpowiedzi i tylko podaje dane wejściowe. **Fake** to uproszczona, ale działająca implementacja (np. repozytorium w pamięci), którą test pyta o stan. **Spy** zapamiętuje wywołania, a test ocenia je po operacji. **Mock** z góry zna oczekiwany przebieg rozmowy i sam zgłasza odstępstwa. O roli decyduje użycie w teście, a nie nazwa klasy czy biblioteki: obiekt z `mock(...)` w Mockito, który tylko zwraca wartość, jest stubem.

Martin Fowler rozróżnia weryfikację stanu (sprawdzamy, co powstało) i weryfikację zachowania (sprawdzamy, jakie metody wywołano). Do zabezpieczenia refaktoryzacji lepiej nadaje się weryfikacja stanu, bo nie zależy od tego, jak kod doszedł do wyniku. Weryfikacja zachowania ma sens tam, gdzie samo wywołanie jest kontraktem: drugie obciążenie karty to prawdziwe pieniądze klienta. Vladimir Khorikov ujmuje to regułą: mockiem zastępuj tylko zależności, których skutki widzą inni (bramka płatności, poczta), a własną bazę sprawdzaj przez stan.

Cena: test pełen mocków powtarza implementację, więc blokuje refaktoryzację. Fake może z kolei działać inaczej niż prawdziwy komponent, dlatego warto puścić na obu ten sam test kontraktowy.

## Sytuacja

`TicketSale.sell` sprzedaje bilety i ma czterech współpracowników z `Ports`: cennik, bramkę płatności, repozytorium sprzedaży i wysyłkę potwierdzeń. Kod produkcyjny jest krótki i w tej scenie się nie zmienia.

`start/SaleSuite` zastępuje każdego współpracownika wyrażeniem lambda, które dopisuje swoją nazwę do listy `calls`. Jedyna asercja porównuje tę listę z oczekiwaną kolejnością:

```java
checks.equal("kolejność wywołań", List.of("priceOf", "charge", "save", "send"), calls);
```

`Variants` zawiera pięć wersji `TicketSale`: poprawną, nieszkodliwą refaktoryzację (cennik czytany dwa razy) i trzy błędy: zła kwota, brak potwierdzenia, podwójne obciążenie karty. Zestaw startowy działa dokładnie odwrotnie, niż powinien: zatrzymuje nieszkodliwą refaktoryzację (lista wywołań ma o jeden `priceOf` więcej) i przepuszcza złą kwotę (kolejność wywołań jest taka sama, a nikt nie patrzy na liczby). Następny programista, który poprawi strukturę `TicketSale`, dostanie czerwony test, a ten, który zepsuje cenę, zielony.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m2/s01 0 1` (0 = start). Wynik każdego zestawu na pięciu wersjach:

| Zestaw | Refaktoryzacja | Zła kwota | Brak potwierdzenia | Podwójne obciążenie |
| --- | --- | --- | --- | --- |
| start: same mocki, kolejność wywołań | **fałszywy alarm** | przepuszcza | wykrywa | wykrywa |
| krok 1: stub i fake | w porządku | wykrywa | przepuszcza | przepuszcza |
| krok 2: dochodzi spy | w porządku | wykrywa | wykrywa | przepuszcza |
| krok 3: dochodzi mock płatności | w porządku | wykrywa | wykrywa | wykrywa |

1. **Stub dla danych, fake dla stanu (`step1`).** Cennik i bramka płatności stają się stubami (lambda zwraca stałą wartość). Repozytorium zastępuje `InMemorySaleRepository`, który naprawdę przechowuje sprzedaż i nadaje numery. Znika lista `calls`, a asercja porównuje zapisany rekord `Sale` z oczekiwanym, łącznie z kwotą 80.00.
   **Dlaczego:** test przestaje opisywać, jak kod pracuje, i zaczyna opisywać, co ma powstać. Refaktoryzacja przechodzi, zła kwota nie. Cena: pusty odbiorca potwierdzeń i stub płatności nie widzą skutków poza repozytorium, więc dwa błędy chwilowo przechodzą.
2. **Spy dla skutku ubocznego (`step2`).** Puste wyrażenie lambda w miejscu wysyłki zastępuje `RecordingReceiptSender`. Nie wysyła maili, tylko zapamiętuje adres i treść. Nowa asercja porównuje listę wysłanych potwierdzeń z oczekiwaną.
   **Dlaczego:** potwierdzenie to skutek, o który klient naprawdę zapyta, ale nie trafia do repozytorium. Spy zapisuje fakty, a ocenę zostawia testowi. Zestaw widzi teraz brak potwierdzenia.
3. **Mock tylko tam, gdzie protokół jest kontraktem (`step3`).** Stub płatności zastępuje `ExpectingPaymentGateway`. Dostaje w konstruktorze oczekiwaną kartę i kwotę, sprawdza je przy każdym wywołaniu i liczy wywołania, a `verify()` na końcu wymaga dokładnie jednego obciążenia.
   **Dlaczego:** liczba obciążeń karty jest częścią umowy z klientem. Liczba odczytów cennika nie jest, dlatego cennik zostaje stubem i nieszkodliwa refaktoryzacja nadal przechodzi.

## Na co uważać

- Nazwa z biblioteki nie przesądza o roli: `mock(...)`, który tylko zwraca wartość, to stub. Liczy się, co test z nim robi.
- Weryfikowanie każdego wywołania zamienia test w kopię implementacji. Zestaw startowy jest tego przykładem.
- Mock bez wywołania `verify()` nie sprawdzi liczby obciążeń. W bibliotekach odpowiada temu `verify(...)` albo tryb „strict”.
- Fake może zachowywać się inaczej niż prawdziwa baza: nie sprawdzi zapytań SQL, ograniczeń unikalności ani transakcji. Do tego potrzebny jest test integracyjny albo wspólny test kontraktowy.
- Wariant „zła kwota” sprzedaje o jeden bilet za dużo, więc w zapisie różni się i kwota, i liczba biletów. Zestaw z kroku 1 i tak go łapie, bo porównuje cały rekord `Sale`.

## Testy

- `S01SuiteQualityTest` - „test testów”: dla każdego zestawu (`start`, `step1`, `step2`, `step3`) uruchamia go na pięciu wersjach z `Variants` i porównuje listę zatrzymanych wersji z tabelą powyżej.
- `startRejectsAHarmlessRefactoringAndMissesTheWrongAmount` dokumentuje problem w `start`: zatrzymuje refaktoryzację i przepuszcza złą kwotę. Gdy poprawisz `start` na żywo, zrobi się czerwony i w komunikacie pokaże, co zatrzymuje Twój zestaw. Jest pomijany, gdy w `start` leży już `InMemorySaleRepository.java` (po `next` albo `jump`).
- `step3CatchesEveryBugAndNothingElse` dowodzi tezy sceny: ostatni zestaw zatrzymuje dokładnie trzy błędy i przepuszcza refaktoryzację.

## Efekt

Cztery współpracowniki, cztery role dobrane do tego, co test ma sprawdzić: cennik podaje dane (stub), repozytorium przechowuje wynik (fake), potwierdzenie jest obserwowanym skutkiem (spy), płatność ma ścisły protokół (mock). Obiekty zastępcze są napisane ręcznie, żeby było widać ich role. Biblioteka w rodzaju Mockito skraca zapis, ale tych decyzji za nas nie podejmie.
