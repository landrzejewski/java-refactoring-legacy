# m6/ex11 – Skaner magazynowy: kody dokładne i korekty z prefiksem

**Do sceny:** m6/s11 · **Slajdy:** 6.11 (w tym „Granice zastosowania mapy poleceń”)
**Technika:** Replace Conditional Dispatcher with Command (Kerievsky) + Łańcuch zobowiązań dla warunku prefiksowego
**Kod:** `start/ScannerTerminal.java` · kontrakt (nie zmieniaj): `ScanStation`, `Stock`, konstruktor `ScannerTerminal(Stock)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m6.ex11_scanner_commands.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Skaner w magazynie wysyła kod operacji i parametry. `ScannerTerminal.scan` to łańcuch warunków:

- kody dokładne `RECEIVE`, `PICK`, `MOVE` i `ADJ_ZERO` (zerowanie przy inwentaryzacji);
- gałąź prefiksowa `code.startsWith("ADJ_")` dla pozostałych korekt – powód to reszta kodu, np. `ADJ_DAMAGED`;
- odpowiedź `unknown code: ...` dla reszty.

Magazyn dostaje nowe operacje (`RETURN_TO_VENDOR`, `RELABEL`), a każda wydłuża tę samą metodę.

## Zadanie

Zamień kody dokładne w polecenia zarejestrowane w mapie, a gałąź prefiksową – w kolejne ogniwo łańcucha, sprawdzane po mapie. Nie zmieniaj odpowiedzi skanera ani skutków w magazynie.

## Kroki

1. **Przeczytaj `ScanStationContractTest`, zwłaszcza `exactAdjZeroWinsOverPrefix` i `codesAreCaseSensitive`.** Zaznacz, które warunki w start się nakładają.
   **Dlaczego:** `ADJ_ZERO` spełnia dwa warunki naraz. O wyniku decyduje kolejność sprawdzania, a mapa tej kolejności nie odtworzy (slajd „Granice zastosowania mapy poleceń”).
2. **Wyodrębnij ciało każdej gałęzi do metody** o sygnaturze `String x(Map<String, String> params)`.
3. **Przenieś metody kodów dokładnych do klas poleceń** (`ScanCommand`) i zarejestruj je w mapie.
   **Dlaczego:** dla kodów dokładnych porównywanych przez `equals` mapa wiernie zastępuje warunek.
4. **Gałąź prefiksową zamień w ogniwo łańcucha** (`canHandle` / `handle`). Terminal pyta najpierw mapę, potem ogniwo prefiksowe, na końcu odpowiada `unknown code`.
   **Dlaczego:** łańcuch zachowuje kolejność, w której stary kod sprawdzał warunki.

## Na co uważać

- **Kolejność nakładających się warunków.** Jeśli prefiks `ADJ_` zostanie sprawdzony przed mapą, `ADJ_ZERO` trafi do korekty ogólnej i rzuci `NumberFormatException` (brak `delta`) – `exactAdjZeroWinsOverPrefix`.
- **Wielkość liter.** W scenie s11 stary kod używał `equalsIgnoreCase`, tu – `equals`. Nie przenoś normalizacji z panelu zaplecza – `codesAreCaseSensitive`.
- **`null`.** Start rzuca `NullPointerException` (`code.equals`). Rozwiązanie robi to samo, bo `Map.of(...).containsKey(null)` też rzuca. Gdybyś użył `HashMap`, `null` doszedłby do ogniwa prefiksowego – sprawdź, że `nullCodeThrows` nadal przechodzi. Zmiana tej odpowiedzi na „unknown code: null” to osobna decyzja.
- **Kolejność skutków w `MOVE`.** Najpierw zdjęcie ze źródła, potem przyjęcie na cel – `moveRemovesThenAdds`.

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone.
- `scan` nie zawiera `if` po nazwie kodu – tylko przejście po ogniwach łańcucha.
- Nowy kod dokładny to nowa klasa i jeden wpis w mapie, a nowa reguła prefiksowa – nowe ogniwo na ustalonej pozycji.

## Rozwiązanie

`solution/`: polecenia `Receive`, `Pick`, `Move`, `ZeroStock`; ogniwa `ExactCodes` (mapa) i `PrefixAdjustment`; `ScannerTerminal` z listą ogniw w kolejności starych warunków. Zwróć uwagę, że łańcuch jest jawny i uporządkowany (`List.of`), a nie wyliczany np. ze zbioru – kolejność ogniw jest częścią zachowania.
