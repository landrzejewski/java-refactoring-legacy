# m2/s02 – Nowy przewoźnik w cenniku dostaw: dwa kapelusze i małe kroki

**Slajdy:** 2.2 (Dwa kapelusze · Znany stan wyjściowy · Cykl pracy z dwoma kapeluszami · Pętla małych kroków · Automatyczne refaktoryzacje i ich granice)
**Technika:** Extract Method, Replace Magic Literal (stałe zamiast literałów) – Fowler; cykl „refaktoryzacja przygotowawcza → czerwony → zielony → porządki” (Beck)
**Kod:** `start/ShippingCostCalculator.java`, `start/*Tracking.java` · kontrakt (nie zmieniaj): `Shipping`, `TrackingLinks`, `CarrierConfiguration` (plik `carriers.properties`), konstruktor `ShippingCostCalculator()`
**Test:** `scripts/warsztat.sh test m2/s02` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

**Dwa kapelusze (Beck, Fowler).** W kapeluszu funkcji zmieniasz zachowanie: dopisujesz test i kod. W kapeluszu refaktoryzacji zmieniasz tylko strukturę, a testy zostają nietknięte. W danej chwili nosisz jeden kapelusz. Gdy obie czynności idą naraz, czerwony test nie mówi, czy zawiodła nowa funkcja, czy stare zachowanie.

**Znany stan wyjściowy.** Pracę zaczynasz, gdy wszystkie testy przechodzą, a w repozytorium jest punkt powrotu. Wtedy czerwony test znaczy jedno: zawiodła ostatnia zmiana.

**Cykl pracy:**

1. Refaktoryzacja przygotowawcza.
2. Czerwony test nowego wymagania.
3. Funkcja, po której test jest zielony.
4. Porządki.

Kroki 2–4 to „czerwony, zielony, refaktoryzacja” z TDD. Każdy etap to osobny commit, bo recenzent ocenia każdy według innego kryterium.

**Pętla małych kroków.** Najmniejsza zmiana, kompilacja, szybkie testy, commit. Błąd w istniejącym zachowaniu, znaleziony w trakcie refaktoryzacji, **zapisuje się i zgłasza właścicielowi reguły**. Poprawka jest zmianą zachowania, więc nie wchodzi do refaktoryzacji.

**Granice automatycznych refaktoryzacji.** IDE zna model programu, ale nie zna napisów w plikach konfiguracji, szablonach, SQL ani nazw używanych przez refleksję.

## Sytuacja

```java
switch (carrier) {
    case "COURIER":
        if (orderValue.compareTo(new BigDecimal("300.00")) >= 0) return new BigDecimal("0.00");
        int kg = (int) weightKg;
        ...
```

Koszt dostawy liczy jeden `switch` na napisach z liczbami wpisanymi wprost. Link śledzenia tworzy klasa, której **prostą nazwę** podaje plik `carriers.properties` (`COURIER=CourierTracking`). Kalkulator tworzy ją przez `Class.forName`.

Wymaganie biznesu: nowy przewoźnik `PARCEL_LOCKER` (paczkomat) za 8.99 zł, darmowy **powyżej** 200 zł.

## Kroki

0. **Znany stan wyjściowy.** Uruchom `StartTest`: wszystko zielone, w tym `parcelLocker` (na start oczekuje „Unknown carrier: PARCEL_LOCKER”). Ustal zakres pracy: tylko `ShippingCostCalculator`, koniec po kroku 3. Commit.
1. **Kapelusz refaktoryzacji: Extract Method i stałe (`step1`).** Każdy przewoźnik dostaje metodę (`courierCost`, `expressCost`, `pickupPointCost`), napisy i liczby trafiają do stałych. Testów nie zmieniasz ani o znak.
   **Dlaczego:** refaktoryzacja przygotowawcza: „najpierw sprawić, by zmiana była łatwa, potem wprowadzić łatwą zmianę” (Beck). Nowy przewoźnik będzie jedną gałęzią i jedną metodą.
   **Odkrycie w trakcie:** `(int) weightKg` obcina wagę, więc 6.7 kg liczy się jak 6 kg, a regulamin mówi o „każdym rozpoczętym kilogramie”. **Nie naprawiamy tego.** Dopisujemy test `knownBug_weightTruncated`, który utrwala obecny wynik (16.99), i zgłaszamy błąd właścicielowi cennika. To jedyny test dopisany w kapeluszu refaktoryzacji: opisuje istniejące zachowanie, którego nikt nie chronił (slajd „Dwa kapelusze”).
2. **Kapelusz funkcji: czerwony test, potem gałąź (`step2`).** Zmieniasz oczekiwanie testu `parcelLocker` (w scenie: hook `supportsParcelLocker()` zwraca `true` w `Step2Test`). Uruchamiasz go na kodzie z kroku 1: jest czerwony z komunikatem „Unknown carrier: PARCEL_LOCKER”. Dopiero wtedy dopisujesz najprostszy kod, po którym test jest zielony: `if` przed `switch` i liczby wprost.
   **Dlaczego:** czerwony test dowodzi, że test sprawdza nową funkcję, a nie coś, co już działało. Prosty kod skraca czas w stanie czerwonym. **To już nie refaktoryzacja – osobny commit i osobny test.**
3. **Kapelusz refaktoryzacji: porządki (`step3`).** Gałąź trafia do `switch` i do metody `parcelLockerCost`, liczby do stałych. Testy z kroku 2 przechodzą bez zmian.
   **Dlaczego:** krok 3 w cyklu TDD. Kod nowej funkcji wygląda jak reszta, a recenzent tego commita sprawdza tylko jedno: czy zachowanie się nie zmieniło.

Historia commitów po scenie:

```
refactor: wyodrębnij koszt każdego przewoźnika (bez zmiany zachowania)
test: utrwal znany błąd obcinania wagi kuriera (zgłoszenie CEN-42)
feat: przewoźnik PARCEL_LOCKER, darmowy powyżej 200 zł
refactor: PARCEL_LOCKER w switch i stałych
```

## Na co uważać

- **Rename klasy wskazanej w konfiguracji.** Zmiana nazwy `CourierTracking` na `CourierTrackingLinks` poleceniem IDE poprawi każde odwołanie w Javie, ale nie napis w `carriers.properties`. Kod się skompiluje, a śledzenie paczek kuriera przestanie działać na produkcji. Łapie to `everyConfiguredClassLoads`. Przed zmianą nazwy wyszukaj ją jako tekst w całym repozytorium, a różnicę przejrzyj także po refaktoryzacji automatycznej (slajd „Automatyczne refaktoryzacje i ich granice”).
- **Naprawianie błędu w trakcie refaktoryzacji.** Zamiana `(int) weightKg` na `Math.ceil` „przy okazji” kroku 1 zmienia cenę. Łapie to `knownBug_weightTruncated`. Gdyby ten test nie istniał, zmiana przeszłaby niezauważona w commicie opisanym jako „bez zmiany zachowania”.
- **Mieszanie kapeluszy.** Dodanie gałęzi PARCEL_LOCKER w kroku 1 razem z Extract Method daje jeden commit, w którym nie da się odróżnić zmiany zachowania od przebudowy. Recenzent musi sprawdzić całość jako zmianę zachowania.
- **„Ujednolicanie” progów w porządkach.** Kurier i punkt odbioru są darmowe od progu włącznie (`>=`), paczkomat powyżej progu (`>`). Wspólna metoda `freeFrom(threshold)` w kroku 3 zmieni wynik dla 200.00 zł. Łapie to `parcelLocker` (przypadek 200.00 → 8.99).
- **Formatowanie całego pliku w tym samym commicie** ukrywa kilka zmienionych linii wśród setek przeformatowanych. Formatowanie to osobny commit.

## Testy

`TwoHatsContractTest` (12 testów) dzieli się na trzy grupy:

- Testy istniejących przewoźników (`@Nested` kurier, ekspres, punkt odbioru) z granicami 149.99/150.00 i 299.99/300.00. Nie zmieniają się w żadnym kroku.
- `parcelLocker` z hookiem `supportsParcelLocker()`. Dla start i step1 oczekuje wyjątku, od step2 nowej ceny. Jawnie pokazuje, w którym kroku zmienia się zachowanie.
- Konfiguracja: każda klasa z `carriers.properties` istnieje w pakiecie kalkulatora i implementuje `TrackingLinks`; linki śledzenia są poprawne.

`Step2Test` i `Step3Test` nadpisują hook. Pozostałe podklasy tylko tworzą kalkulator.

## Efekt

Następny przewoźnik to jedna stała, jedna gałąź i jedna metoda. Historia zmian pokazuje osobno refaktoryzację, znany błąd i funkcję, więc każdy commit da się ocenić i cofnąć niezależnie. Błąd wagi czeka na decyzję właściciela cennika z gotowym testem, który przy poprawce trzeba świadomie zmienić.

## Pytanie kontrolne

Dlaczego w kapeluszu refaktoryzacji nie dopisuje się testów nowego zachowania, a nie poprawia się znalezionego błędu? Co tracisz, jeśli zrobisz jedno i drugie w tym samym commicie?
