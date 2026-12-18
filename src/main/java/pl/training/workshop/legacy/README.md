# Stary system CineLegacy - punkt wyjścia warsztatu

**Kod:** `CinemaManager.java`, `LegacyDb.java`, `LegacyMailer.java`, `LegacyPaymentGateway.java`
**Test:** `mvn -q test -Dtest=CinemaManagerGoldenMasterTest` (albo ⌃R w IntelliJ na `CinemaManagerGoldenMasterTest`)
**Slajdy:** część 1 (kod legacy) oraz 2.7 (test charakteryzujący i golden master)

## Rola w warsztacie

To jest „kod zastany”, od którego zaczyna się cały warsztat. `CinemaManager` obsługuje seanse, rezerwacje, cennik, płatności, zwroty, punkty lojalnościowe, powiadomienia, raport dzienny i rozliczenia z dystrybutorem. Wszystko w jednej klasie, na tablicach `Object[]`, kodach `int` i kwotach `double`.

Sceny modułów 2-9 to małe fragmenty tego kodu albo jego kopie, każdy z jednym problemem do rozwiązania. Ten pakiet jest ich wspólnym źródłem: jeśli scena mówi „tak jak w starym `CinemaManager`”, to tutaj można to sprawdzić.

**Tego kodu nie refaktoryzujemy.** Jest celowo zły i ma taki zostać, bo jest materiałem wszystkich modułów. Sceny, które pracują na całym systemie, mają własne kopie:

- m7/s13 to pełna kopia (`CinemaManager` i trzy klasy `Legacy*`), na której prowadzimy kampanię Remove God Class;
- m9/s06 zaczyna od wyniku tej kampanii i dzieli system na moduły;
- m8/s01 kopiuje pętlę cennika z `book()`, a m8/s03 jej uproszczoną wersję.

Ten sam system istnieje w C# (`csharp/src/Training.Workshop/Legacy`) i TypeScript (`typescript/src/workshop/legacy`). Wszystkie trzy wersje dają identyczny wynik golden master.

## Teoria: golden master

Kod legacy to według Michaela Feathersa kod bez testów. Zanim cokolwiek w nim zmienimy, potrzebujemy siatki bezpieczeństwa. Specyfikacji tu nie ma, więc jedynym źródłem wiedzy o zachowaniu jest sam kod.

Golden master (wynik wzorcowy, slajd 2.7) rozwiązuje ten problem bez rozumienia każdej reguły. Uruchamiamy program dla ustalonych danych, zapisujemy cały obserwowalny wynik do pliku i zatwierdzamy go. Każdy kolejny przebieg porównuje nowy wynik z zatwierdzonym. Test nie mówi, czy zachowanie jest poprawne. Mówi tylko, czy się zmieniło, i to wystarcza, żeby bezpiecznie refaktoryzować.

Dwa warunki skuteczności: wynik musi być powtarzalny (dlatego zegar jest podmieniany na stały, patrz `CinemaManager.clock`) i różnica musi być czytelna dla człowieka. Zatwierdzenie nowego pliku bez przeczytania różnic usuwa całą ochronę.

## Jak działa golden master tego systemu

- `src/test/java/pl/training/workshop/legacy/CinemaManagerScript.java` odgrywa „jeden dzień kina”: trzy seanse, pięć rezerwacji, rezerwacje błędne, płatności (także odrzucona), wygaśnięcie po 15 minutach, anulowanie z wczesnym i późnym zwrotem, wejście na seans, punkty, wolne miejsca, raport dzienny i dwa rozliczenia.
- Wynik to pełny wektor zachowania obserwowalnego: wartości zwrócone przez metody, wszystkie maile i SMS-y z `LegacyMailer.SENT` oraz wszystkie obciążenia i zwroty z `LegacyPaymentGateway.CHARGES`.
- `CinemaManagerGoldenMasterTest` porównuje ten tekst z plikiem `src/test/resources/workshop/cinema-manager.approved.txt`. Ten plik jest wspólny dla Javy, C# i TypeScript.
- Kopie w m7/s13 i m9/s06 mają własne testy golden master (`S13GoldenMasterTest`, `S06GoldenMasterTest`) z tym samym scenariuszem i tym samym zatwierdzonym wynikiem.

## Zapachy i sceny, które je naprawiają

| Zapach | Gdzie w kodzie | Sceny |
| --- | --- | --- |
| God Class: dziewięć obszarów odpowiedzialności w jednej klasie | cały `CinemaManager` | m3/s07 (SRP), m7/s13 (Remove God Class), m9/s06 (modularny monolit) |
| Rekordy jako `Object[]` z indeksami zamiast pól | `LegacyDb.SCREENINGS`, `LegacyDb.BOOKINGS`, `s[3]`, `b[10]` | m7/s13 krok 3 (klasa `Booking` i repozytorium) |
| Kody typu `int` i `String` opisane tylko komentarzem | format `1/2/3`, status `0-4`, typ biletu `N/S/E/C` | m6/s03 (format jako typ), m6/s08 (status jako Stan), m6/s01 (zniżki jako Strategia) |
| Magiczne liczby | `25.00`, `0.25`, `5`, `10`, `3.00`, `0.10`, `1.08`, `500.00` | m4/s03 (stałe z nazwą), m4/s02 (zmienne wyjaśniające) |
| `double` na pieniądze, ręczne `Math.round` | `book`, `cancel`, `dailyReport` | m7/s14 (zwrot na `BigDecimal`), m8/s01 i m8/s03 (nowy cennik na [`Money`](../shared/README.md)) |
| Grot strzały: główna ścieżka na trzecim poziomie `if` | `book` | m7/s07 (Remove Arrowhead), m7/s12 (Return ASAP) |
| Długa metoda z kilkoma odpowiedzialnościami | `book` (walidacja, wycena, zapis, mail), `dailyReport` | m7/s03 (Break Responsibilities), m4/s04 (Extract Method), m7/s02 (Method Object), m7/s05 (Break Method) |
| Flaga sterująca w parametrze | `book(..., boolean web, boolean ownGlasses)` | m7/s10 (`web` steruje opłatą; `ownGlasses` to dana klienta, a nie flaga) |
| Przejścia statusu rozsiane po metodach | `pay`, `cancel`, `use`, `expireOld` | m6/s08 (Replace State-Altering Conditionals with State), m4/s10 (Encapsulate Field) |
| Powiadomienia i punkty wołane na sztywno z płatności | `pay` (mail, SMS, `LOYALTY`) | m6/s09 (Observer), m9/s05 (zdarzenia domenowe) |
| Reguła zwrotu wpleciona w anulowanie | `cancel` | m2/s02 (testy reguły), m4/s12 (Encapsulate Conditional), m6/s12 (jeden i wiele biletów), m7/s14 (zmiana kontraktu) |
| Cennik wpleciony w rezerwację | pętla w `book` | m8/s01 (Branch by Abstraction), m8/s03 (Parallel Run) |
| Próg VIP zapisany przy seansie, a nie przy sali | `s[5]` w `book` | m4/s08 (Move Field) |
| Duplikacja wiedzy | punkty `(int) (x / 10)` w `pay` i `cancel`, zwalnianie miejsc w `cancel` i `expireOld` | m3/s01 (DRY), m7/s04 (Remove Duplication) |
| Globalny stan i statyczne zależności bez szwu | `LegacyDb`, `LegacyMailer`, `LegacyPaymentGateway`, statyczny `clock` | m7/s01 (Break Dependencies), m7/s15 (wektor zachowania), m9/s02 (właściciel tabeli) |
| Raport: liczenie i formatowanie w jednym miejscu, dwóch odbiorców | `dailyReport` | m3/s07 (SRP), m6/s16 (Form Template Method), m7/s13 krok 4 (`ReportService`) |

Numery scen odpowiadają katalogom `mN/sNN_nazwa` i tabelom w [spisie warsztatu](../README.md).

## Dziwactwa, które golden master utrwala

Refaktoryzacja nie naprawia błędów. Poniższe zachowania są w zatwierdzonym wyniku albo wynikają z kodu, więc kopia po refaktoryzacji musi je zachować. Poprawka to osobna, świadoma zmiana zachowania.

- `book` sprawdza zajętość miejsc przed zapisem, ale nie wykrywa duplikatu w jednym żądaniu: `{"A1", "A1"}` przejdzie i zostanie policzone dwa razy.
- `pay` przyjmie płatność za rezerwację starszą niż 15 minut, jeśli nikt jeszcze nie wywołał `expireOld`.
- `cancel` liczy pełne godziny (`Duration.toHours` obcina), więc 23 godziny i 59 minut to już zwrot 50%.
- `settlement` daje dystrybutorowi minimum 500.00 nawet wtedy, gdy film nic nie zarobił.
- `freeSeats` dla nieznanego seansu rzuca `NullPointerException`, a pozostałe metody zwracają tekst `"ERROR: ..."`.
- Błędy to zwykłe napisy `"ERROR: ..."`, a nie wyjątki. Klienci rozpoznają je po prefiksie, więc treść komunikatu jest częścią kontraktu.

## Testy

- `CinemaManagerGoldenMasterTest` - porównuje pełny wektor zachowania „jednego dnia kina” z `cinema-manager.approved.txt`. Wykryje każdą zmianę kwoty, treści wiadomości, kolejności maili i operacji na bramce.
- `CinemaManagerScript` - sam scenariusz. Ma metodę `main`, więc można go uruchomić i obejrzeć wynik, np. gdy trzeba zrozumieć różnicę zgłoszoną przez test.
