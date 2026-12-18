# m4/ex10 – Opłata za dostawę: dwie trójki, trzydziestka i stawka VAT

**Do sceny:** m4/s10 · **Slajdy:** 4.10
**Technika:** zastąpienie magicznego literału / Replace Magic Literal
**Kod:** `start/ShippingFees.java` · kontrakt (nie zmieniaj): `FeeCalculator`, `FeeQuote`, `CourierApi`, konstruktor `ShippingFees(CourierApi)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m4.ex10_shipping_fees.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

`ShippingFees.fee` liczy opłatę za dostawę. W kodzie są literały `30` (w warunku i w komunikacie), `3` (trzy razy, w dwóch różnych rolach), `1`, `0.23` (dwa razy) i `100`. Dział sprzedaży chce darmowej dostawy już od 2 sztuk. Zespół infrastruktury chce 5 prób połączenia z kurierem, bo jego API jest niestabilne. Obie prośby dotyczą „trójki”, ale nie tej samej.

## Zadanie

Nadaj nazwy literałom, które wyrażają decyzje. Zostaw te, które ich nie wyrażają. Wynik i komunikaty mają się nie zmienić.

## Kroki

1. **Klasyfikacja.** Wypisz każdy literał i decyzję, którą wyraża: próg darmowej dostawy (handel), liczba prób API (technika), limit wagi paczki (kurier), stawka VAT (prawo), `1` i `100` (brak decyzji).
   **Dlaczego:** krok 1 mechaniki. Bez niego dwie trójki trafią do jednej stałej.
2. **Stałe.** ⌥⌘C **bez** „Replace all occurrences” przy trójkach: `FREE_SHIPPING_MIN_ITEMS`, `COURIER_API_MAX_ATTEMPTS`, `MAX_PARCEL_WEIGHT_KG`, `VAT_RATE`.
   **Dlaczego:** jedna stała na decyzję, nawet gdy wartości są równe.
3. **Komunikat.** Tekst „paczka cięższa niż 30 kg” zbuduj ze stałej, ale tak, żeby się nie zmienił.
   **Dlaczego:** komunikat to też zachowanie (`weightLimit`).
4. **Pomyśl o miejscu.** Która z tych wartości powinna trafić do konfiguracji, bo zmienia się bez wydania? (Podpowiedź: limit kuriera i liczba prób.)

## Na co uważać

- **`new BigDecimal(0.23)`.** Opis zmienia się na „w tym 23.0000000000000009992…% VAT”. Łapie to `twoItemsPayGross` (sprawdzone na kopii rozwiązania). Kwota po zaokrągleniu akurat się nie zmienia, ale opis już tak.
- **Jedna `THREE`.** Wspólna stała nie zmienia dziś wyniku. Gdy jednak sprzedaż obniży próg do 2, liczba prób też spadnie do 2. Testy `threeItemsShipForFree` i `givesUpAfterThreeAttempts` sprawdzają obie reguły osobno.
- **Granice.** `>=` dla progu darmowej dostawy, `>` dla limitu wagi (30 kg wolno).

## Gotowe, gdy

- `StartTest` jest zielony.
- Każda decyzja ma własną stałą z nazwą według roli, a `1` w pętli i `100` przy procentach zostały literałami.
- `VAT_RATE` powstaje z napisu.

## Rozwiązanie

`solution/ShippingFees.java`. Komentarz klasy mówi, które literały zostały i dlaczego.
