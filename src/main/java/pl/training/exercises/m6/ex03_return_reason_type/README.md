# m6/ex03 – Powód zwrotu zapisany trzyliterowym napisem

**Do sceny:** m6/s03 · **Slajdy:** 6.3 i 6 („Przebieg refaktoryzacji do wzorca”)
**Technika:** Replace Type Code with Class (Fowler, wyd. 1; Kerievsky)
**Kod:** `start/ReturnItem.java` i jego klienci w `start/` · kontrakt (nie zmieniaj): `ReturnRecords`, konstruktor `ReturnDesk()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m6.ex03_return_reason_type.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Klient podaje powód zwrotu, a system zapisuje go jako trzyliterowy kod: `DMG` (uszkodzony), `WRG` (niezgodny z zamówieniem), `NLN` (rozmyślenie). Kod czytają cztery klasy:

- mapper bazy;
- regulamin (`ReturnPolicy`: kto płaci za odesłanie);
- raport dla działu jakości;
- oględziny w magazynie.

Każda z nich porównuje napisy. `setReason("DGM")` się skompiluje, a etykieta opisze literówkę jako „Rozmyślenie”.

Dział jakości chce dodać powód „Wada fabryczna” (kod `DEF`), za który sklep też płaci. Dziś trzeba znaleźć każde porównanie napisów i pamiętać o regulaminie, etykiecie i raporcie.

## Zadanie

Zastąp napis typem `ReturnReason`, który przechowuje dotychczasowe kody. Kod ma być tłumaczony na typ raz, przy odczycie z bazy. Etykieta i reguła kosztu odesłania mają trafić do typu.

Nie zmieniaj:

- kodów w bazie i w raporcie;
- etykiet;
- zachowania dla nieznanych kodów (poza jedną świadomą zmianą opisaną niżej);
- konstruktora `ReturnDesk()`.

## Kroki

Po każdym kroku uruchom testy. `StartTest` ma być zielony.

1. **Utwórz `enum ReturnReason` z kodami `DMG`, `WRG`, `NLN`** i metodą `fromCode(String)`. Nieznany kod niech da `NO_LONGER_NEEDED`, bo tak działał start.
   **Dlaczego:** typ przechowuje dotychczasowe kody (slajd 6.3, mechanika, punkt 1). Decyzja o nieznanych kodach jest jawna i w jednym miejscu.
2. **Zmień typ pola w `ReturnItem`.** Konstruktor i setter niech na razie przyjmują `String` i tłumaczą go na typ, a getter zwraca kod.
   **Dlaczego:** klienci się nie zmieniają, więc jeśli coś pęknie, winna jest translacja.
3. **Przełączaj klientów po jednym:** mapper (`fromCode` przy odczycie, `code()` przy zapisie), oględziny, regulamin, raport. Na końcu usuń stałe `String` i setter z `String`.
   **Dlaczego:** kod tłumaczy się raz, na granicy z bazą. W środku krąży już tylko typ.
4. **Przenieś etykietę i regułę „sklep płaci” do `ReturnReason`.**
   **Dlaczego:** obie zależą wyłącznie od kodu. Nowy powód to jedna linia w `enum`.

## Na co uważać

- **`name()` zamiast kodu.** `DAMAGED.name()` to `DAMAGED`, a baza i dział jakości oczekują `DMG`. Łapią to `exportWritesLegacyCodes` i `markDamagedWritesCode`.
- **Wielkość liter i nieznane kody.** Start porównuje napisy dokładnie, więc `dmg` to nieznany kod, czyli rozmyślenie bez zwrotu kosztów. `equalsIgnoreCase` albo `orElseThrow` w `fromCode` to zmiana zachowania dla błędnych danych. Wykrywa ją `unknownCodeMeansNoLongerNeeded`.
- **Świadoma zmiana: nieznany kod w raporcie.** Typ wyliczeniowy nie przechowa `dmg`, więc w raporcie rozwiązania nieznany kod zamienia się w `NLN`. Test `unknownCodeInExport` opisuje to hookiem `keepsUnknownCodeAsIs()`, nadpisanym w `SolutionTest`. To już nie refaktoryzacja: w projekcie byłby to osobny commit z osobnym testem, uzgodniony z działem jakości (albo najpierw naprawa danych w bazie).

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone. Po kroku 2 `unknownCodeInExport` w `StartTest` pada: to oczekiwany sygnał zmiany zachowania. Zatwierdź ją świadomie, nadpisując w `StartTest` hook `keepsUnknownCodeAsIs()` tak jak w `SolutionTest`.
- Żadna klasa poza `ReturnReason` nie zawiera napisów `"DMG"`, `"WRG"` ani `"NLN"`.
- `ReturnItem` nie ma metod przyjmujących ani zwracających `String` jako powód.

## Rozwiązanie

Rozwiązanie jest w katalogu `solution/`. Zwróć uwagę na dwie rzeczy:

- `ReturnReason` ma trzy pola: kod, etykietę i regułę kosztu odesłania. `ReturnPolicy` tylko pyta typ.
- `fromCode` to jedyne miejsce, w którym zapada decyzja o nieznanych kodach. Gdy dział jakości zdecyduje się odrzucać błędne wiersze, zmiana obejmie jedną metodę i jeden test.
