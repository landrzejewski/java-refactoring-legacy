# m1/ex04 – Sześć parametrów przesyłki: tabela zapachów i obiekt adresu

**Do sceny:** m1/s04 · **Slajdy:** 1.4
**Technika:** rozpoznanie i badanie zapachów (Mäntylä), Introduce Parameter Object (Fowler)
**Kod:** `start/ShipmentDesk.java` · kontrakt (nie zmieniaj): `ShipmentCreation` (stara sygnatura), konstruktor `ShipmentDesk()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m1.ex04_shipment_address.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Dział wysyłki tworzy przesyłki metodą:

```java
createShipment(String street, String city, String zip, boolean fragile, boolean express, double weight)
```

Przewoźnik wymaga od przyszłego miesiąca numeru lokalu i kraju na etykiecie. Dziś oznacza to dwa kolejne parametry `String` obok trzech istniejących, we wszystkich miejscach wywołania. Ostatnio ktoś zamienił w jednym wywołaniu miasto z kodem pocztowym. Kompilator tego nie wykrył, a paczka wróciła.

## Zadanie

1. Wypisz zapachy w `createShipment` jako tabelę: zapach | gdzie | grupa Mäntyli | jaką zmianę utrudnia. Wpisz ją do notatek albo do tego README.
2. Wprowadź obiekt parametru `Address(street, city, zip)` z nową sygnaturą `createShipment(Address, fragile, express, weight)`. Stara sygnatura ma budować `Address` i delegować.

Nie zmieniaj wyników, komunikatów, kolejności walidacji ani typu `double`.

## Kroki

1. **Tabela zapachów.** Dla każdego zapachu odpowiedz na pierwsze pytanie badania (slajd 1.4): jaką zmianę utrudnia i jaki błąd może przy niej powstać?
   **Dlaczego:** zapach bez wskazanej zmiany nie generuje kosztów. Tutaj zmiana jest konkretna: nowe pola adresu.
2. **Przeczytaj `ShipmentContractTest`** i wskaż testy, które pilnują pułapek wpisanych w tabelę.
   **Dlaczego:** testy charakteryzujące to warunek bezpiecznego kroku.
3. **Utwórz `record Address(String street, String city, String zip)`** bez walidacji.
   **Dlaczego:** obiekt parametru nadaje nazwę zlepkowi danych. Walidację rozważysz osobno, bo zmienia kolejność błędów.
4. **Dodaj nową sygnaturę z `Address`,** przenieś do niej ciało metody, a starą zamień na delegację.
   **Dlaczego:** klienci starej sygnatury działają dalej, a migrują po jednym.
5. **Nazwij liczby** (12.99, 5, 1.5, 7).
   **Dlaczego:** ten sam powód co w scenie: nazwa mówi, co znaczy liczba.

## Na co uważać

- **Zamiana miasta i kodu.** `new Address(street, zip, city)` kompiluje się bez błędu. Łapie to `zipBeforeCity`.
- **Walidacja w konstruktorze `Address`.** Konstruktor wywoływany w starej sygnaturze sprawdziłby kod pocztowy przed wagą. Przy obu wartościach błędnych zmieni się komunikat. Łapie to `weightValidatedBeforeZip`.
- **Kolejność dopłat.** Express podwaja koszt razem z dopłatą za kruche: (12,99 + 7) × 2 = 39,98, a nie 32,98. Łapie to `expressDoublesFragileSurchargeToo`.
- **`double weight` zostaje.** Zamiana na `BigDecimal` to nie refaktoryzacja (slajd 2.1).

## Gotowe, gdy

- `StartTest` jest zielony.
- Masz tabelę z co najmniej czterema zapachami, każdy z grupą Mäntyli i zmianą, którą utrudnia.
- Stara sygnatura ma jedną instrukcję: `return createShipment(new Address(...), ...)`.
- Test podobny do `SolutionTest.addressSignatureGivesSameLabel` przechodzi dla Twojej nowej sygnatury.

## Rozwiązanie

Kod jest w `solution/Address.java` i `solution/ShipmentDesk.java`. Wzorcowa tabela:

| Zapach | Gdzie | Grupa (Mäntylä) | Jaką zmianę utrudnia |
| --- | --- | --- | --- |
| długa lista parametrów | 6 parametrów, w tym 2 `boolean` | rozrost | nowe pola adresu to 7. i 8. parametr; wywołanie `(…, true, false, 2.0)` jest nieczytelne |
| zlepki danych | `street`, `city`, `zip` zawsze razem | rozrost | numer lokalu i kraj trzeba dopisać w każdym wywołaniu; łatwo pomylić kolejność |
| obsesja typów prostych | adres jako trzy `String`, kod jako napis, waga `double` | rozrost | kompilator nie odróżni miasta od kodu |
| liczby bez nazw | `12.99`, `5`, `1.5`, `7` | poza taksonomią (Replace Magic Literal) | zmiana cennika przewoźnika |
| rozbieżne zmiany | walidacja, cennik i format etykiety w jednej metodzie | utrudnienia zmian | metoda zmienia się przy zmianie cennika i przy zmianie wymagań przewoźnika |

`Address` nie waliduje danych celowo. Walidacja w konstruktorze to dobry kolejny krok, ale jako świadoma zmiana zachowania (kolejność błędów), z osobnym testem i osobnym commitem.
