# Moduł 9. Od monolitu spaghetti do modularnego monolitu - warsztat CineLegacy

Sześć scen pokazuje, jak podzielić istniejący system na moduły bez przepisywania go i bez rozbijania na mikroserwisy. Pracujemy w jednej aplikacji z jedną bazą danych. Pierwsze pięć scen ćwiczy po jednej decyzji: podział pakietów, własność tabel, granice modeli, granicę transakcji i komunikację przez zdarzenia. Szósta składa je w kampanię na całym CineLegacy, chronioną tym samym golden masterem co stary system.

## Teoria

**Granice na kilku poziomach (slajd 9.1).** Metoda, klasa, moduł, kontekst i usługa to granice odpowiedzialności na różnych poziomach. Na każdym odpowiadają na to samo pytanie: co zmienia się razem, a co niezależnie. Koszt błędnej granicy rośnie z poziomem: granicę pakietu przesuwa się w IDE w godzinę, granicę mikroserwisu miesiącami. Dlatego granice sprawdza się najpierw w jednym wdrożeniu.

**Moduł według biznesu (slajd 9.3).** Pakiety według warstw technicznych (`model`, `repository`, `service`) pokazują technikę, a nie to, co system robi. Pakiety według obszarów biznesu (`repertoire`, `sales`, `loyalty`) trzymają razem model, reguły i dane jednego obszaru, pozwalają ukryć wnętrze i pokazują zależności w importach. API modułu mówi, co zrobić (`loyalty.award`), a nie jak zapisać (`loyalty.save`).

**Własność danych (slajd 9.6).** Moduły bez wspólnych importów mogą być sprzężone przez wspólne tabele. Właściciel tabeli to jedyny moduł, który ją zmienia i zna jej kolumny. Inni proszą go o operację albo czytają to, co opublikował. Kolejność: zapis, odczyt, uprawnienia w bazie.

**Kontekst ograniczony (slajd 9.5).** To samo słowo znaczy co innego w różnych działach. Każdy kontekst ma własny model, a na granicy dane się tłumaczy: dostawca publikuje stabilny kontrakt (język opublikowany), a odbiorca zamienia go na swój model w jednym miejscu (warstwa antykorupcyjna).

**Agregat (slajdy 9.2, 9.7).** Grupa danych, która musi być spójna natychmiast, z jednym obiektem wejściowym, który pilnuje reguł. Jedna transakcja zmienia jeden agregat, inne agregaty wskazuje się identyfikatorem, a równoczesne zmiany wykrywa optymistyczna blokada.

**Zdarzenia (slajd 9.8).** Zdarzenie domenowe odwraca zależność: nadawca ogłasza fakt i nie zna odbiorców. Skrzynka nadawcza zapisuje zdarzenie w tej samej transakcji co zmianę stanu, a idempotentny odbiorca znosi powtórzenia przy dostarczaniu co najmniej raz.

**Kolejność podziału (slajd 9.9).** Pakiety, dane, komunikacja, ochrona granic. Po każdym etapie system działa, a testy charakteryzujące dają ten sam wynik co stary system.

## Jak pracować ze sceną

- `start/` to stan wyjściowy z problemem. Tu pracujesz, gdy robisz zadanie z `src/main/resources/md/warsztat/zadania/09-od-monolitu-do-modulow.md`.
- `step1/`, `step2/`, ... to kompletne snapshoty po każdym ruchu. Pliki na poziomie sceny (np. `CinemaApi`, `Database`, `Faults`) są wspólne dla wszystkich wariantów.
- Każda scena ma test równoważności (klient widzi to samo w każdym wariancie) i test architektury (kto od kogo zależy, kto zna którą tabelę). Testy opisujące stan `start` są pomijane, gdy w `start` leży już późniejszy krok.
- Polecenia (Windows: `scripts\warsztat.cmd` z tymi samymi argumentami):

```bash
scripts/warsztat.sh list m9              # sceny modułu i ich kroki
scripts/warsztat.sh test m9/s01          # testy jednej sceny
scripts/warsztat.sh diff m9/s02 0 1      # co zmienia krok 1 względem start
scripts/warsztat.sh next m9/s01          # następny krok do start + podsumowanie zmian
scripts/warsztat.sh reset m9/s01         # przywraca start z repozytorium
```

## Narzędzie `tools/ModuleMap`

`tools` nie jest sceną. To pomocnicze narzędzie testów architektury: około stu linii bez żadnej biblioteki, które z plików źródłowych jednego wariantu sceny buduje mapę modułów.

- **Moduł** to bezpośredni podkatalog wariantu, np. `step2/sales`. Pliki leżące w samym wariancie (`CinemaApp`, `CinemaManager`, `LegacyDb`) nie należą do żadnego modułu.
- **Zależność** to import typu z innego modułu tego samego wariantu. Import z gwiazdką też się liczy.
- **Tabela** to wywołanie `table("nazwa")` (scena s02) albo pole wspólnej bazy `LegacyDb.NAZWA` (scena s06).

Użycie w teście:

```java
var map = new ModuleMap(Path.of("src/main/java/pl/training/workshop/m9/s06_modularmonolith/step1"));
map.dependencies();   // np. "notifications -> sales", "sales -> notifications", ...
map.foreignTypes();   // np. "notifications uses sales.Formats", "sales uses notifications.NotificationService", ...
map.cycles();         // ["notifications <-> sales"], wykrywa też cykle przez kilka modułów
map.tables();         // ["loyalty: LOYALTY", "repertoire: SCREENINGS", "reporting: SCREENINGS", "sales: BOOKINGS, LOYALTY, SCREENINGS"]
```

Test architektury porównuje te listy z listą zapisaną w kodzie testu. Nowa zależność między modułami czerwieni test, więc wymaga świadomej zmiany widocznej w przeglądzie kodu. Narzędzie ma własny test `ModuleMapTest` na stałej próbce kodu.

Ograniczenia: narzędzie czyta tekst, a nie skompilowany kod. Nie widzi nazw kwalifikowanych użytych bez importu, a tekst w komentarzu traktuje jak kod. Wystarcza do pokazania zasady na warsztacie. W projekcie produkcyjnym użyj ArchUnit, Spring Modulith, osobnych modułów Maven lub Gradle albo JPMS.

## Spis

| Scena | Temat | Techniki | Kroki | Test |
| --- | --- | --- | --- | --- |
| [s01_packagebymodule](s01_packagebymodule/README.md) | Pakiety według modułów zamiast warstw technicznych | Move Class, API modułu, ukrycie wnętrza | 3 | `S01EquivalenceTest`, `S01ArchitectureTest` |
| [s02_tableownership](s02_tableownership/README.md) | Jedna baza danych, jeden właściciel tabeli | Move Method, opublikowany odczyt, schemat na moduł | 3 | `S02EquivalenceTest`, `S02TableOwnershipTest` |
| [s03_boundedcontexts](s03_boundedcontexts/README.md) | Konteksty ograniczone - trzy znaczenia słowa „seans” | Extract Class, język opublikowany, warstwa antykorupcyjna | 3 | `S03EquivalenceTest`, `S03ContextMapTest` |
| [s04_aggregate](s04_aggregate/README.md) | Agregat i granica transakcji - miejsce sprzedane raz | Encapsulate Collection, referencja przez identyfikator, optymistyczna blokada | 3 | `S04EquivalenceTest`, `S04ConcurrencyTest` |
| [s05_domainevents](s05_domainevents/README.md) | Zdarzenia domenowe i skrzynka nadawcza | zdarzenie domenowe, skrzynka nadawcza, idempotentny odbiorca | 3 | `S05EquivalenceTest`, `S05DependencyTest`, `S05FailureTest` |
| [s06_modularmonolith](s06_modularmonolith/README.md) | Kampania: CineLegacy jako modularny monolit | pakiety, właściciele danych, zdarzenia, test architektury | 4 | `S06GoldenMasterTest`, `S06ArchitectureTest` |

## Sugerowana kolejność

- **Ścieżka krótka (~70 min):** s01, s02, s06. Pokazuje podział monolitu od początku do końca.
- **Ścieżka pełna (~2 h 10 min):** s01, s02, s03, s04, s05, s06.

Przed modułem warto znać m7/s13 (podział God Class): `s06/start` to dokładnie jej ostatni krok. Z modułu 8 przydaje się Strangler Fig (m8/s02): s06 korzysta z tej samej idei fasady, która utrzymuje stare API, gdy kod pod spodem się przenosi.
