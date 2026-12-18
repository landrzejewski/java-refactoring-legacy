# Moduł 9, scena s03. Konteksty ograniczone - trzy znaczenia słowa „seans”

**Techniki:** Extract Class, Move Method, język opublikowany, warstwa antykorupcyjna · **Slajdy:** 9.5
**Kod:** `start/model/Screening.java` · **Test:** `scripts/warsztat.sh test m9/s03` (albo ⌃R w IntelliJ na `S03EquivalenceTest` i `S03ContextMapTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/09-od-monolitu-do-modulow.md`, sekcja „Scena s03”

## Teoria

**Kontekst ograniczony** (bounded context, Evans) to obszar, w którym słowa i modele mają jedno znaczenie. Dla repertuaru seans to pozycja na plakacie, dla sprzedaży to cena miejsca, dla rozliczeń to licencja od dystrybutora. Jedna klasa, która łączy te znaczenia, ma pola trzech działów, a każda jej zmiana wymaga uzgodnień ze wszystkimi.

Na granicy kontekstów model się **tłumaczy**, a nie współdzieli. Dostawca danych publikuje **język opublikowany**: mały, stabilny kontrakt. Odbiorca ma **warstwę antykorupcyjną**, czyli jedno miejsce, które zna kształt cudzych danych i zamienia je na własny model. Gdy dostawca zmieni nazwę pola, zmienia się tylko tłumacz.

Powtórzenie pola w dwóch modelach (np. tytułu) nie łamie DRY: tytuł na plakacie i tytuł z umowy zmieniają się z różnych powodów, więc są różną wiedzą. Kontekst to jednak duża rzecz, z własnym językiem i ekspertami. Nie tworzy się go dla jednego pola.

## Sytuacja

`start/model/Screening` ma pola trzech działów i dwie reguły, które nie mają ze sobą nic wspólnego: cennik (`price`) i stawkę dystrybutora (`distributorPercent`). Najciekawsza jest flaga `special`:

```java
return isSpecial() ? price.plus(Money.of("5.00")) : price;   // sprzedaż: dopłata 5 zł
...
if (isSpecial() || row.week() == 1) {                          // rozliczenia: stała stawka 50%
```

Dla repertuaru `special` oznacza spotkanie z gościem. Gdy marketing zechce pokaz z gościem bez dopłaty, trzeba będzie rozplątać trzy znaczenia jednego słowa, a zmiana ceny może zmienić rozliczenie z dystrybutorem.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m9/s03 0 1` (0 = start).

1. **Własne modele sprzedaży i rozliczeń (`step1`).** W sprzedaży powstaje `PricedScreening` (cena bazowa, próg VIP, dopłata), w rozliczeniach `LicensedScreening` (dystrybutor, tytuł z umowy, tydzień, stała stawka). Reguły przechodzą do nich ze wspólnej klasy (Extract Class, Move Method). Małe metody `priced` i `licensed` tłumaczą wspólny `Screening` na własny model.
   **Dlaczego:** nazwy pochodzą z rozmów z ludźmi: kasa mówi „dopłata”, księgowość „tytuł z umowy”. Wieloznaczne `special` zostaje tylko w metodach tłumaczących, gdzie dostaje właściwe znaczenie. Krok jest mały, bo wszyscy nadal korzystają ze wspólnej klasy.
2. **Wspólna klasa znika (`step2`).** Repertuar dostaje `ProgrammeEntry` z flagą `guestVisit`. Każdy moduł tworzy swój model prosto z wiersza tabeli, więc `model.Screening` nie ma już użytkowników i znika razem z pakietem.
   **Dlaczego:** modele są niezależne. To jednak stan przejściowy: tabelę czytają wszystkie trzy moduły, czyli nie ma ona właściciela (problem ze sceny s02).
3. **Język opublikowany i warstwa antykorupcyjna (`step3`).** Repertuar zostaje właścicielem tabeli `screenings` i publikuje rekord `ScreeningDetails`, w którym zamiast `special` jest `guestVisit`. Sprzedaż i rozliczenia dostają po jednej klasie tłumaczącej: `ScreeningTranslator` i `LicenceTranslator`.
   **Dlaczego:** decyzja „pokaz z gościem ma dopłatę” jest zapisana w sprzedaży, a „pokaz z gościem rozliczamy stałą stawką” w rozliczeniach. Jeśli repertuar zmieni nazwę pola, poprawia się dwie klasy tłumaczące, a nie reguły cen.

## Na co uważać

- `ScreeningDetails` zawiera pola potrzebne obu odbiorcom, więc jest szerszy niż potrzeby jednego z nich. To świadomy kompromis. Gdyby rósł bez końca, lepsze będą dwa osobne odczyty.
- Opublikowanie całego modelu wewnętrznego jako kontraktu. Wtedy każda zmiana wewnątrz znowu dotyczy wszystkich.
- Kontekst utożsamiany z tabelą albo ekranem. Granicę wyznacza znaczenie słów i powód zmiany.
- Warstwa antykorupcyjna między kontekstami o prawie identycznym języku. Prosty rekord wystarczy.

## Testy

- `S03EquivalenceTest` - plakat zwykłego seansu i pokazu z gościem, cena miejsca zwykłego i VIP z dopłatą i bez, rozliczenie w pierwszym tygodniu, pokaz z gościem w drugim tygodniu (stała stawka) i polski film bez tytułu oryginalnego. Wynik identyczny w czterech wariantach.
- `S03ContextMapTest` - mapa kontekstów zapisana w kodzie. W `step1` każdy moduł używa `model.Screening`. W `step2` modułów nic nie łączy, ale wspólną tabelę czytają trzy pliki. W `step3` sprzedaż i rozliczenia znają tylko `Repertoire` i `ScreeningDetails`, a tabelę czyta już tylko repertuar.

## Efekt

Zamiast jednej klasy z polami trzech działów są trzy małe modele i jeden kontrakt. Kodu jest trochę więcej, ale każda reguła ma właściciela, a każdy dział mówi swoim językiem. To ta sama decyzja co w m3/s02: dwie rzeczy wyglądają tak samo, ale zmieniają się z różnych powodów.
