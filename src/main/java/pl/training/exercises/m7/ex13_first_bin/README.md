# m7/ex13 – Szukanie wolnej lokacji pod blokadą mapy magazynu

**Do sceny:** m7/s13 · **Slajdy:** 7.13
**Technika:** natychmiastowy zwrot (Return ASAP), Extract Method; na końcu świadoma zmiana zachowania (`finally`)
**Kod:** `start/Warehouse.java` · kontrakt (nie zmieniaj): `BinFinder`, `Bin`, `BinLock`, konstruktor `Warehouse(List<Bin>, BinLock)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m7.ex13_first_bin.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Przy przyjęciu dostawy magazynier pyta system o pierwszą lokację, w której zmieści się paczka. Na czas szukania mapa lokacji jest zablokowana, żeby nikt inny nie zarezerwował tego samego miejsca. `Warehouse.firstBinWithCapacity` zakłada blokadę przed pętlą i zwalnia ją po pętli. Wynik trzyma w zmiennej `result`, a pętlę zatrzymuje flaga `found`.

Kierownik zmiany chce dodać regułę „pomijaj lokacje zarezerwowane dla zwrotów”. W obecnym kształcie każdy nowy warunek trzeba zgrać z flagą i zmienną wyniku.

## Zadanie

Doprowadź `firstBinWithCapacity` do postaci z natychmiastowym zwrotem: bez flagi, bez zmiennej wyniku, z pętlą `for`. Blokada ma być zakładana i zwalniana dokładnie tak jak w start.

Nie zmieniaj:

- licznika `inspected` (trafiona lokacja też się liczy);
- warunku pojemności (`>=`);
- konstruktora `Warehouse`.

## Kroki

Po każdym kroku uruchom testy. `StartTest` ma być zielony.

1. **Wyodrębnij pętlę do `search(qty)`.** `lock.lock()` i `lock.unlock()` zostają w `firstBinWithCapacity`.
   **Dlaczego:** `return` w metodzie, w której `unlock()` stoi po pętli, pominąłby zwolnienie blokady. Po wyodrębnieniu wczesny zwrot kończy tylko `search`.
2. **Zastąp `result = ...; found = true;` instrukcją `return`.** `inspected++` zostaje przed warunkiem.
   **Dlaczego:** od tej linii wynik jest ostateczny. Licznik przed `return` liczy także trafioną lokację.
3. **Usuń flagę i zmienną wyniku, `while` → `for`.** Końcowy `return` to `Optional.empty()`.
   **Dlaczego:** flaga i zmienna wyniku są martwe. Warunek pętli mówi już tylko, czy zostały lokacje.
4. **(Zmiana zachowania, osobny commit.)** Zdecyduj, czy blokada ma być zwalniana także po wyjątku. Jeśli tak, przenieś `unlock()` do `finally` i w `StartTest` nadpisz `releasesLockOnFailure()` na `true` – w tym samym commicie.
   **Dlaczego:** start po wyjątku zostawia mapę zablokowaną. Poprawka jest pożądana, ale to już nie refaktoryzacja – osobny commit i osobny test.

## Na co uważać

- **`unlock()` po pętli.** Ruch: `return` w trafieniu bez wcześniejszego wyodrębnienia `search`. Blokada nie jest zwalniana. Łapie to `lockReleasedAfterHit`.
- **Licznik przed `return`.** Ruch: `inspected++` po warunku. Łapie to `hitCountsInspectedBin` (2 zamiast 3).
- **`finally` działa też po wyjątku.** Ruch: od razu `try { return search(qty); } finally { lock.unlock(); }`. Lokacja w inwentaryzacji (`free == null`) rzuca NPE, a start w takim przypadku blokady nie zwalniał. Łapie to `failureAndLock`, dopóki hook nie zostanie świadomie zmieniony.
- **Odwrócona granica.** Ruch: przepisanie warunku na `bin.free() > qty`. Łapie to `exactCapacityIsEnough`.

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone.
- `firstBinWithCapacity` zawiera tylko blokadę i wywołanie `search`.
- `search` nie ma zmiennej `result` ani flagi `found`, a pętla to `for`.
- Jeśli wykonałeś krok 4, zmiana hooka jest w tym samym commicie co `finally`, a nie razem z krokami 1–3.

## Rozwiązanie

Rozwiązanie jest w `solution/Warehouse.java`. Kroki 1–3 to czysta refaktoryzacja. `finally` w kroku 4 jest oznaczone komentarzem, a `SolutionTest` nadpisuje hook `releasesLockOnFailure()`. Zwróć uwagę, że wynik zostaje opakowany w `Optional.ofNullable`, tak jak w start. `Optional.of` rzuciłby NPE dla lokacji bez kodu.
