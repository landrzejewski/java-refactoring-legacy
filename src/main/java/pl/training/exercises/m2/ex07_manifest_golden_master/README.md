# m2/ex07 – Manifest wysyłek dla przewoźnika: wynik wzorcowy z maską, potem szew zegara

**Do sceny:** m2/s07 · **Slajdy:** 2.7
**Technika:** wynik wzorcowy (golden master, approval testing), maskowanie zmiennych części wyniku, Parameterize Constructor (`Clock`, `Locale`)
**Kod:** `start/ShipmentManifestExporter.java` · kontrakt (nie zmieniaj): `ManifestExport`, `Shipment`, konstruktor `ShipmentManifestExporter()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m2.ex07_manifest_golden_master.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Co wieczór magazyn wysyła przewoźnikom manifest nadanych paczek, czyli plik CSV z komentarzami. Na manifest składają się:

- nagłówek ze znacznikiem czasu `Instant.now()`;
- wiersze `paczka;przewoznik;waga_kg;miasto`;
- podsumowanie.

Wagi formatuje `String.format("%.1f", ...)` bez `Locale`. Na serwerze z polskimi albo niemieckimi ustawieniami przewoźnik dostaje `2,5`, a na maszynie dewelopera `2.5`. Nikt nie wie dokładnie, jakie reguły formatowania obowiązują.

Przewoźnik zapowiedział zmianę formatu. Zanim ktoś ruszy kod, trzeba utrwalić obecny wynik.

## Zadanie

1. Napisz test wyniku wzorcowego dla start, bez zmiany kodu: maska znacznika czasu i ustalone `Locale.GERMANY`.
2. Wprowadź szwy `Clock` i `Locale`, zachowując konstruktor bezargumentowy.
3. Dopisz test bez maski, ze stałym zegarem.

## Kroki

1. **Pierwszy przebieg wyniku wzorcowego.** W teście ustaw `Locale.setDefault(Locale.GERMANY)` i przywróć je w `@AfterEach`. Zamaskuj linię `# wygenerowano: ...` napisem `<czas>`. Wywołaj `Approvals.verify("m2-ex07-…", tekst)`. Pierwszy przebieg zostawi plik `.received`.
   **Dlaczego:** maska usuwa zmienność bez zmiany kodu, a `Locale` w teście sprawia, że wynik nie zależy od maszyny (slajd „Powtarzalność testu”).
2. **Przeczytaj `.received`, zanim go zatwierdzisz.** Sprawdź ręcznie:
   - `12.25` → `12,3` (zaokrąglenie połówki w górę);
   - `0.35` → `0,4`;
   - suma `22,1`;
   - miasta wielkimi literami z polskimi znakami.

   Dopiero potem zmień nazwę pliku.
   **Dlaczego:** zatwierdzenie bez czytania czyni z błędnego wyniku wzorzec (slajd „Wynik wzorcowy”).
3. **Szwy (Parameterize Constructor).** Dodaj `ShipmentManifestExporter(Clock clock, Locale locale)`. Konstruktor bezargumentowy deleguje do `Clock.systemUTC()` i domyślnych ustawień regionalnych, czytanych przy każdym eksporcie. Wynik wzorcowy z maską ma przejść bez zmian.
4. **Test bez maski.** Ze stałym zegarem `2026-03-02T07:30:00Z` linia brzmi `# wygenerowano: 2026-03-02T07:30:00Z`. Dodaj też test jawnego `Locale.US` przy domyślnym `GERMANY`.
   **Dlaczego:** dopiero szew pozwala sprawdzić część, którą wcześniej trzeba było maskować.

## Na co uważać

- **Maska zbyt szeroka.** Wyrażenie, które maskuje każdą liczbę albo każdą linię zaczynającą się od `#`, ukryje też podsumowanie. Maska ma objąć tylko to, co zależy od chwili uruchomienia.
- **`Locale.setDefault` bez przywrócenia** zmienia wynik innych testów w tej samej JVM. Test robi się zależny od kolejności uruchamiania. Przywracaj w `@AfterEach`.
- **Odczyt domyślnego `Locale` w konstruktorze** zamiast przy eksporcie zmienia moment decyzji o formacie dla starych wywołań. Użyj `Supplier<Locale>` albo odczytu w `export`.
- **`toUpperCase()` też zależy od ustawień regionalnych** (w tureckim „i” daje „İ”). Rozwiązanie świadomie zostawia go bez zmian: szew dotyczy formatu liczb, a wielkie litery to osobna decyzja z własnym testem. Zapisz to jako znane ryzyko.
- **Suma `double`** (`22,1`) jest liczona w `double`. Zamiana na `BigDecimal` „przy okazji” to zmiana zachowania dla części danych (slajd 2.1).

## Gotowe, gdy

- `StartTest` przechodzi z zatwierdzonym plikiem (testy szwu są pominięte przez `assumeTrue`), a `SolutionTest` przechodzi w całości.
- Plik `src/test/resources/approved/m2-ex07-shipment-manifest.txt` jest ten sam dla start i rozwiązania.
- Konstruktor bezargumentowy istnieje i działa jak w start.

## Rozwiązanie

`solution/ShipmentManifestExporter.java` i `ManifestContractTest` (hook `hasSeams()` nadpisany w `SolutionTest`). Zwróć uwagę na dwie rzeczy:

- Formatowanie wag jest w jednej metodzie `kilograms(...)`, która korzysta z wstrzykniętego `Locale`.
- Test bez maski porównuje cały manifest z zatwierdzonym plikiem, w którym `<czas>` zastąpiono znaną wartością. Jeden plik wzorcowy obsługuje oba testy.
