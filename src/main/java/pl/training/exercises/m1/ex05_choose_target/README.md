# m1/ex05 – Zaplecze sklepu: LCOM, grupy metod i ranking punktów zapalnych przed wyborem celu

**Do sceny:** m1/s05 · **Slajdy:** 1.5 (oraz 1.2, „Rozkład kosztów w systemie”)
**Technika:** LCOM (Chidamber, Kemerer), punkty zapalne i współzmienność (Tornhill), GQM (Basili)
**Kod:** `start/Analysis.java` · kontrakt (nie zmieniaj): `TargetAnalysis`, `BackOfficeShape`, konstruktor `Analysis()`; dane: `src/test/resources/m1/git-log-backoffice.txt`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m1.ex05_choose_target.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Zespół ma jeden sprint na refaktoryzację i trzy kandydatów:

- `ShopBackOffice` – klasa w stylu `ShopManager`;
- `PriceList` – najczęściej zmieniany plik w repozytorium;
- `LegacyTaxReport` – klasa, której złożoność straszy w każdym raporcie SonarQube.

Każdy w zespole ma swojego faworyta. Cel (GQM): mniej błędów i szybsze zmiany w obszarach, które będą zmieniane. Pytanie: który plik jest jednocześnie trudny i często zmieniany, i jak go podzielić?

## Zadanie

W `start/Analysis.java` zaimplementuj trzy metody. Narzędzia z `pl.training.workshop.m1.s05_metrics.metrics` wolno użyć.

1. `lcom()`: LCOM klasy opisanej w `BackOfficeShape.FIELDS_BY_METHOD`.
2. `methodClusters()`: grupy metod połączone wspólnymi polami, także pośrednio (A dzieli pole z B, B z C).
3. `refactoringTarget(log, złożoność)`: pierwszy punkt zapalny.

Na koniec dopisz w tym README krótkie uzasadnienie wyboru (3–5 zdań z liczbami).

## Kroki

1. **Policz LCOM ręcznie dla czterech pierwszych metod,** potem użyj `Cohesion.lcom`.
   **Dlaczego:** jeśli wynik narzędzia Cię zaskoczy, nie rozumiesz jeszcze metryki. Wartości z narzędzi porównuje się w czasie, a nie z progami z literatury.
2. **Znajdź grupy metod** (składowe spójne grafu „metody ze wspólnym polem”).
   **Dlaczego:** LCOM = 27 mówi, że klasa łączy kilka odpowiedzialności, ale nie mówi, ile ich jest ani które to są. Grupy są kandydatami do Extract Class (punkt 4.6).
3. **Zbuduj ranking punktów zapalnych** (`HotspotRanking.from`) i zwróć pierwszy plik.
   **Dlaczego:** sama liczba zmian albo sama złożoność wskazuje złego kandydata. Liczy się iloczyn.
4. **Sprawdź współzmienność** (`ChangeCoupling.from(log, 3, 0.5)`) i dopisz uzasadnienie.
   **Dlaczego:** współzmienność pokazuje, która grupa metod zmienia się razem z innym plikiem, więc od której zacząć.

## Na co uważać

- **„Najwięcej zmian = cel”.** `PriceList` ma 20 zmian, ale złożoność 3. Taki plik czyta się i zmienia tanio. Łapie to `targetIsNeitherOnlyFrequentNorOnlyComplex`.
- **„Najwyższa złożoność = cel”.** `LegacyTaxReport` (złożoność 90) nie zmienił się ani razu od roku, więc nie płaci się za niego odsetek (slajd 1.3). Może poczekać. Ten sam test.
- **Grupy przez pośrednie połączenia.** `sendNewsletter` nie dzieli pola z `registerCustomer`, ale oba dzielą pola z `subscribe`. Należą więc do jednej grupy. Łapie to `threeMethodClusters`.
- **Fałszywa precyzja.** Ranking z jednego roku historii i złożoności z jednego narzędzia to wskazówka, a nie wyrok. W uzasadnieniu podaj, czego dane nie mówią (np. planów produktu).

## Gotowe, gdy

- `StartTest`: 4 testy, 0 pominiętych, 0 czerwonych.
- W README jest uzasadnienie z liczbami: zmiany, złożoność, LCOM, grupy, współzmienność.

## Rozwiązanie

Kod jest w `solution/Analysis.java`. Przykładowe uzasadnienie:

> Cel: `ShopBackOffice.java`. W ostatnim roku zmienił się 14 razy przy złożoności 60 (wynik 840, następny `PriceList` ma 60). `LegacyTaxReport` ma złożoność 90, ale zero zmian, więc odkładamy go z przeglądem za kwartał (obserwacja). LCOM = 27, a metody tworzą trzy rozłączne grupy: katalog i ceny, klienci z lojalnością i newsletterem, raport. Pierwsza do wydzielenia jest grupa katalogu i cen: `ShopBackOffice` i `PriceList` mają 10 wspólnych commitów (stopień 0,59), czyli zmiany cennika ciągną za sobą zmiany w klasie zaplecza. Dane nie obejmują planu produktu. Jeśli w kolejnym kwartale planowany jest nowy program lojalnościowy, kolejność grup trzeba ponownie ocenić.
