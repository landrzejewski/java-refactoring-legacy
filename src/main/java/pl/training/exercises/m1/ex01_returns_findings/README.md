# m1/ex01 – Dział zwrotów: pięć obserwacji do zamiany na ustalenia z dowodem

**Do sceny:** m1/s01 · **Slajdy:** 1.1
**Technika:** test charakteryzujący, klasyfikacja ustaleń (defekt, zapach, dług, ryzyko, ograniczenie), opis problemu: fakt, kontekst, konsekwencja, dowód
**Kod:** `start/ReturnsDesk.java`, `start/ReturnsDeskFindings.java` · kontrakt (nie zmieniaj): `RefundCalculation`, `Finding`, `FindingKind`, `Observation`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m1.ex01_returns_findings.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

`ReturnsDesk` liczy, ile pieniędzy oddać klientowi za zwrócony towar. Kod nie ma testów. Przegląd działu zwrotów zostawił pięć obserwacji (`Observation.O1` … `O5`), zapisanych jako luźne zdania. Kierownik pyta: „co z tym robimy?”. Bez rodzaju i dowodu każda obserwacja jest tylko opinią, więc nie da się ustalić, co jest pilne, co trzeba naprawić, a czego nie wolno ruszać.

## Zadanie

1. Dopisz testy charakteryzujące granic 14/15 i 30/31 dni. W kontrakcie są już testy ścieżek głównych.
2. Dla każdej obserwacji O1–O5 utwórz w `start/ReturnsDeskFindings.all()` jedno `Finding` z rodzajem i wszystkimi czterema częściami opisu.

Nie zmieniaj zachowania `ReturnsDesk`. Defekt O1 zostaje utrwalony, a nie naprawiony.

## Kroki

1. **Uruchom `StartTest`.** Testy klasyfikacji są pominięte (skipped), bo mapa ustaleń jest pusta.
   **Dlaczego:** test pominięty mówi „jeszcze nie sprawdzono”, a czerwony mówiłby „zepsute”. To dwie różne informacje.
2. **Dopisz testy granic** w `ReturnsDeskContractTest`: 14., 15., 30. i 31. dzień dla ceny 100,00 zł. Najpierw przewiduj wynik, potem uruchom test i wpisz to, co zwrócił kod.
   **Dlaczego:** test charakteryzujący utrwala to, co kod robi. Jeśli przewidywanie się nie zgadza, znalazłeś regułę znaną tylko z kodu.
3. **Sklasyfikuj O1–O5.** Dla każdej obserwacji zadaj pytania z tabeli slajdu 1.1: czy narusza wymaganie? czy tylko utrudnia zmianę? czy to warunek z zewnątrz? czy może przynieść szkodę?
   **Dlaczego:** rodzaj wyznacza postępowanie (`FindingKind.handling()`). Defekt się naprawia, ograniczenie izoluje, a zapach bada.
4. **Dopisz dowód do każdego ustalenia:** nazwę testu, numer zgłoszenia albo przepis.
   **Dlaczego:** rekord `Finding` odrzuca opis bez dowodu. Opis z dowodem da się porównać z innymi i przedyskutować.

## Na co uważać

- **O1 to nie zapach.** Narusza regulamin, więc jest defektem (`catalogPriceIsDefect`). Nie naprawiaj go teraz: test `refundUsesCatalogPrice` ma zostać zielony.
- **O3 to nie dług.** Termin 14 dni wynika z ustawy, więc jest ograniczeniem (`fourteenDaysIsConstraint`). Dług to struktura kodu, która podnosi koszt zmian (slajd 1.3, „Co nie jest długiem technicznym”).
- **O4 to dług, a nie tylko zapach,** bo ma dowód odsetek: zgłoszenie SHOP-412. Sama duplikacja bez dowodu kosztu byłaby zapachem.
- **Granica `> 14`.** 14. dzień to jeszcze pełny zwrot. Jeśli wpiszesz w teście „połowa”, test będzie czerwony na start: opisałeś wymaganie, a nie zachowanie.
- **Granica `> 30`.** 30. dzień to jeszcze połowa minus opłata.

## Gotowe, gdy

- `StartTest` nie ma testów pominiętych ani czerwonych.
- `ReturnsDeskContractTest` ma cztery nowe testy granic.
- Każde ustalenie ma dowód, który da się sprawdzić (test, zgłoszenie, przepis).

## Rozwiązanie

`solution/ReturnsDeskFindings.java` zawiera wzorcową klasyfikację, a grupa „granice” w `SolutionTest` wzorcowe testy granic. Zwróć uwagę, że dowodem O1 i O5 są testy charakteryzujące. Przy O5 test jest jedynym zapisem reguły, którą zna tylko jedna osoba.
