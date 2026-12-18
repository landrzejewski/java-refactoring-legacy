# m6/ex15a – Walidator manifestu nadania, który skleja i obcina średniki

**Do sceny:** m6/s15a · **Slajdy:** 6.15 („Gromadzenie wyniku w wielu metodach”, „Przeniesienie gromadzenia do parametru zbierającego”)
**Technika:** Move Accumulation to Collecting Parameter
**Kod:** `start/ShipmentManifestValidator.java` · kontrakt (nie zmieniaj): `ManifestValidation`, `Manifest`, `Parcel`, konstruktor `ShipmentManifestValidator(Clock)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m6.ex15a_shipment_manifest.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Magazyn przed przekazaniem paczek kurierowi sprawdza manifest nadania: przewoźnika, paczki (etykieta, waga do 31,5 kg, najwyżej 20 sztuk) i datę odbioru. Wynik to `VALID` albo `INVALID: problem; problem`.

`checkCarrier`, `checkParcels` i `checkPickup` zwracają fragmenty zakończone `"; "`. `validate` skleja je w `StringBuilder` i obcina dwa ostatnie znaki przez `setLength`. `checkParcels` sama skleja problemy wszystkich paczek.

Integracja z API kuriera wymaga teraz listy problemów zamiast jednego napisu. Dziś trzeba by zmienić format w czterech metodach naraz.

## Zadanie

Wprowadź parametr zbierający (np. `ManifestProblems` z `add(String)` i `report()`), do którego metody pomocnicze dopisują problemy. Format wyniku ma być tylko w nim.

Nie zmieniaj:

- tekstu wyniku, kolejności problemów ani wyjątku dla daty w złym formacie,
- konstruktora walidatora.

## Kroki

1. **Utwórz klasę parametru z `report()`.** `validate` tworzy ją i składa przez nią wynik. Fragmenty ze starych metod przyjmij przez tymczasową metodę, która obcina `"; "`.
   **Dlaczego:** format wyniku od razu ma jedno miejsce, a metody pomocnicze jeszcze się nie zmieniają.
2. **Przenoś metody po jednej:** `checkCarrier`, potem `checkParcels`, na końcu `checkPickup`. Każda dostaje parametr i dopisuje problemy przez `add`.
   **Dlaczego:** jedna metoda to jeden przebieg testów. W `checkParcels` znika ręczne sklejanie problemów paczek.
3. **Usuń tymczasową metodę i `setLength`.**
   **Dlaczego:** nikt już nie zwraca fragmentów z separatorem.

## Na co uważać

- **Właściciel parametru.** Obiekt tworzy `validate`, osobno dla każdego wywołania. Pole w walidatorze przenosi problemy jednego manifestu do następnego. Łapie to `validatorCanBeReused` – także po wyjątku w połowie walidacji.
- **Wyjątek w połowie.** `checkPickup` rzuca `DateTimeParseException` dla daty w złym formacie, nawet gdy wcześniej znaleziono problemy. Nie zamieniaj tego na kolejny problem w raporcie (`malformedPickupDatePropagates`). To byłaby zmiana zachowania: osobny commit i osobny test.
- **Kolejność wewnątrz `checkParcels`.** Najpierw etykieta, potem waga, paczki w kolejności manifestu, a „za dużo paczek” na końcu (`parcelProblemsInOrder`, `tooManyParcelsComesAfterParcelProblems`).
- **Granice.** 31,5 kg i odbiór dziś są dozwolone (`boundaries`).

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone.
- Żadna metoda pomocnicza nie zwraca `String` i nie zna separatora `"; "` ani prefiksu `INVALID: `.
- Parametr zbierający jest zmienną lokalną `validate`, a nie polem.

## Rozwiązanie

Rozwiązanie jest w `solution/`. Zwróć uwagę na dwie rzeczy:

- `ManifestProblems.report()` to jedyne miejsce z `VALID`, `INVALID: ` i `"; "`. Wynik jako lista dla API kuriera to jedna nowa metoda tej klasy.
- Gdy `checkPickup` rzuci wyjątek, częściowo wypełniony `ManifestProblems` przepada razem z wywołaniem – jest lokalny, więc nie ma czego sprzątać.
