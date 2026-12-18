# m2/ex01 – Zwrot pieniędzy za towar: najpierw tabela skutków, potem Extract Method

**Do sceny:** m2/s01 · **Slajdy:** 2.1
**Technika:** Extract Method (Fowler); inwentaryzacja zachowania obserwowalnego przed refaktoryzacją
**Kod:** `start/RefundService.java` · kontrakt (nie zmieniaj): `Refunds`, `ReturnBook`, `RefundGateway`, `Ledger`, `SmsSender`, `ReturnData`, konstruktor `RefundService(ReturnBook, RefundGateway, Ledger, SmsSender)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m2.ex01_refund_effects.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Dział zwrotów oddaje klientom pieniądze metodą `RefundService.refund(returnId)`. Reguła potrąceń wygląda tak:

- za otwarte opakowanie potrąca się 15%;
- przy zamówieniach poniżej 100 zł potrąca się koszt odesłania 9.99;
- kwota zwrotu nigdy nie jest ujemna.

Po wypłacie metoda zapisuje korektę w dzienniku księgowym (plik czytany co noc przez system finansowy), oznacza zgłoszenie jako rozliczone i wysyła klientowi SMS.

Wszystko dzieje się w jednej metodzie. Księgowość chce wkrótce zmienić format korekty, a obsługa klienta treść SMS. Zanim ktokolwiek to zrobi, metoda ma zostać podzielona tak, żeby każdy skutek miał jedno miejsce.

## Zadanie

Podziel `refund` metodą Extract Method na kroki z nazwami: walidacja zgłoszenia, obliczenie kwoty, korekta księgowa, powiadomienie. Nie zmieniaj żadnego skutku obserwowalnego ani kontraktu.

## Kroki

1. **Wypełnij tabelę skutków, zanim otworzysz testy.** Dla każdego wiersza wpisz konkretny skutek z `start/RefundService.java`:

   | rodzaj skutku (slajd 2.1) | skutek w `refund` | test, który go pilnuje |
   | --- | --- | --- |
   | zwracana wartość | | |
   | wyjątki (typ, komunikat, moment) | | |
   | stan po operacji | | |
   | komunikacja z innymi systemami | | |
   | dane zapisane na zewnątrz | | |
   | zależność od otoczenia | | |
   | kolejność skutków | | |

   **Dlaczego:** test, który sprawdza tylko część skutków, nie wykryje zmiany w pozostałych (slajd „Zachowanie obserwowalne”). Tabela pokazuje, co jeszcze nie jest chronione.
2. **Porównaj tabelę z `RefundEffectsContractTest`.** Dla każdego wiersza znajdź test. Jeśli w Twojej tabeli jest skutek bez testu, dopisz test w podklasie `StartTest` i sprawdź, że przechodzi na start.
   **Dlaczego:** dopiero wtedy wiesz, że refaktoryzacja ma kryterium sprawdzenia.
3. **Extract Method dla walidacji** (oba wyjątki) i uruchom testy.
4. **Extract Method dla obliczenia kwoty** i uruchom testy.
5. **Extract Method dla korekty i SMS** i uruchom testy. Metoda `refund` ma się czytać jak lista skutków w kolejności z kontraktu.
   **Dlaczego (3–5):** jeden ruch to jeden przebieg testów. Jeśli coś pęknie, wiadomo, który ruch to zrobił (slajd 2.2, „Pętla małych kroków”).

## Na co uważać

- **Moment wyjątku.** Sprawdzenie „już rozliczony” musi zostać przed wypłatą. Przeniesione za `gateway.refund` daje ten sam komunikat, ale klient dostaje pieniądze dwa razy. Łapie to `alreadyRefunded`, bo dziennik zdarzeń ma być pusty.
- **Kolejność skutków.** Bramka, dziennik, rozliczenie, SMS. Zamiana kolejności SMS i bramki powoduje, że przy awarii bramki klient dostaje SMS o zwrocie, którego nie było. Łapią to `effectsInOrder` i `gatewayFailureChangesNothing`.
- **Format wiersza księgowego** (`KOREKTA;R-2;ZAM-2;-102.00`) to dane zapisane na zewnątrz: kropka dziesiętna i minus niezależnie od ustawień regionalnych. Łapie to `ledgerLineFormat`.
- **Ustawienia regionalne w SMS.** `String.format("%.2f", ...)` bez `Locale` daje „102,00” na serwerze z niemieckimi albo polskimi ustawieniami. „Ujednolicenie” z formatem księgowym zmienia treść SMS. Łapie to `smsFollowsDefaultLocale`.
- **Próg 100 zł liczony od zapłaconej kwoty**, a nie od kwoty po potrąceniu 15%. Przy Extract Method łatwo przekazać do metody już pomniejszoną kwotę. Dla 110 zł otwartego towaru wynik się wtedy zmieni. Zastanów się, czy kontrakt ma test, który to wykrywa. Jeśli nie, dopisz go (dobry przykład wiersza tabeli bez testu).

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone, a tabela skutków ma test w każdym wierszu.
- `refund` ma najwyżej siedem linii i każda odpowiada jednemu skutkowi albo jednemu obliczeniu.
- Konstruktor, komunikaty wyjątków, format korekty i treść SMS są bez zmian.

## Rozwiązanie

`solution/RefundService.java`. Zwróć uwagę na trzy rzeczy:

- Obie walidacje są w jednej metodzie `refundableReturn`, wywoływanej przed wszystkimi skutkami.
- `computeRefund` dostaje całe zgłoszenie, więc próg 100 zł nadal porównuje kwotę zapłaconą.
- `notifyCustomer` zachowuje `String.format` bez `Locale`, z komentarzem, dlaczego.

Wypełniona tabela:

| rodzaj skutku | skutek | test |
| --- | --- | --- |
| wartość | kwota po potrąceniach, nie mniej niż 0.00 | `fullAmount`, `openedPackage`, `openedAndSmall`, `neverNegative` |
| wyjątki | `IllegalArgumentException("Unknown return: …")`, `IllegalStateException("Return … already refunded")`, przed skutkami | `unknownReturn`, `alreadyRefunded` |
| stan | zgłoszenie rozliczone; po awarii bramki nie | `markedRefunded`, `gatewayFailureChangesNothing` |
| komunikacja | jeden zwrot w bramce, jeden SMS | `effectsInOrder` |
| dane na zewnątrz | wiersz `KOREKTA;id;zamówienie;-kwota` | `ledgerLineFormat` |
| otoczenie | separator dziesiętny w SMS | `smsFollowsDefaultLocale` |
| kolejność | bramka → dziennik → rozliczenie → SMS | `effectsInOrder` |
