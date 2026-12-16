# Warsztat CineLegacy - praktyczne sceny do prezentacji

CineLegacy to wymyślony, stary system kina. Obsługuje seanse, sale, miejsca, bilety, zniżki, rezerwacje, płatności, powiadomienia, raporty i rozliczenia z dystrybutorem. Na jego kodzie pokazujemy na żywo techniki z modułów 2-9. Każdy temat ze slajdów ma swoją krótką **scenę**: kod wyjściowy, kolejne kroki, gotowe snapshoty i testy.

Slajd wyjaśnia ideę, a scena pokazuje ją krok po kroku na kodzie. Przewodnik każdej sceny zawiera ponumerowane zmiany, kod przed i po oraz komentarz, więc można z niego korzystać także bez prowadzącego.

Warsztat ma trzy wersje o tych samych scenach i krokach: [Java](../warsztat/00-cinelegacy.html), C# (ta strona) i [TypeScript](../warsztat-typescript/00-cinelegacy.html). Skrypt prowadzącego wybiera wersję opcją `--lang java|cs|ts`.

Wersja C# ma te same reguły biznesowe i oczekiwane wyniki co wersja Java. Tam, gdzie mechanizm języka jest inny, przewodnik ma w scenie akapit **Różnica względem Javy**.

## Jak zbudowana jest scena

```text
csharp/src/Training.Workshop/
    Shared/Money.cs                 wspólny typ wartości (nie refaktoryzujemy go)
    Legacy/                         stary system: CinemaManager (God Class), LegacyDb, LegacyMailer, LegacyPaymentGateway
    M6/S08State/
        IPayments.cs, Status.cs     stabilne typy kontraktu sceny (opcjonalnie)
        Start/                      kod wyjściowy - na nim pracujemy na żywo
        Step1/ Step2/ ...           gotowe snapshoty po każdym kroku przewodnika
csharp/tests/Training.Workshop.Tests/
    Legacy/CinemaManagerGoldenMasterTest
    Support/Scene                   te same przypadki dla Start i każdego kroku ([Theory] + [MemberData])
    M6/S08State/S08EquivalenceTest ...
```

- Każda scena w przewodniku zaczyna się od sekcji "W skrócie": co robimy, na czym polega zasada lub technika i jaki jest efekt. Można ją przeczytać sali przed pokazem.
- `Start` zawiera zapach albo pułapkę. Prowadzący otwiera go w Rider i wykonuje ruchy opisane w przewodniku.
- `StepN` to kompletny stan kodu po kroku N. Klasy mają te same nazwy co w `Start`, różni się tylko namespace (`...S08State.Step2` zamiast `...S08State.Start`). Ostatni krok jest rozwiązaniem wzorcowym.
- Test równoważności sceny uruchamia **te same przypadki** na `Start` i na każdym kroku. Jeśli po ruchu na żywo test jest zielony, zachowanie się nie zmieniło.
- Sceny, w których zmiana zachowania jest tematem (np. Design by Contract, zmiana kontraktu, nowa reguła biznesowa), mają osobne oczekiwania dla wariantów. Przewodnik mówi to wprost.

## Narzędzie prowadzącego: `scripts/warsztat.sh`

```bash
scripts/warsztat.sh --lang cs list            # wszystkie sceny i ich kroki
scripts/warsztat.sh --lang cs list m6         # sceny jednego modułu
scripts/warsztat.sh --lang cs test m6/s08     # testy jednej sceny (dotnet test)
scripts/warsztat.sh --lang cs test m6         # testy całego modułu
scripts/warsztat.sh --lang cs diff m6/s08 1 2 # co dokładnie zmienia krok 2 (0 = start), w kolorach
scripts/warsztat.sh --lang cs diff m6/s08 1 2 --word  # zmiany podświetlone w obrębie linii
scripts/warsztat.sh --lang cs jump m6/s08 2   # skopiuj step2 do start - przeskok, gdy brakuje czasu
scripts/warsztat.sh --lang cs next            # następny krok do start (ostatnio używana scena)
scripts/warsztat.sh --lang cs prev            # krok wstecz
scripts/warsztat.sh --lang cs status          # który krok jest teraz w start
scripts/warsztat.sh --lang cs reset m6/s08    # przywróć start z repozytorium po pokazie
scripts/warsztat.sh html            # wygeneruj strony HTML i prezentację (Node.js)
```

> `reset` przywraca `Start` z gita, więc sceny muszą być zapisane w ostatnim commicie. Przed zajęciami: `cd csharp && dotnet test` (wszystko zielone) i `git status` (czysty `Start`).

Opcja `--lang cs` wybiera wersję C#. Skrypt zapamiętuje ostatnio użyty język i scenę, więc `next`, `prev` i `status` działają potem bez argumentów.

Skrypt działa na macOS, Linuksie i Windows (wymaga Node.js i Gita). W systemie Windows zamiast `scripts/warsztat.sh` użyj `scripts\warsztat`, np. `scripts\warsztat next`.

Przewodnik podaje skróty klawiszowe Rider (układ klawiszy IntelliJ) dla macOS. Odpowiedniki w Windows i Linuksie:

| Ruch | macOS | Windows i Linux |
|---|---|---|
| Extract Method | ⌥⌘M | Ctrl+Alt+M |
| Extract Variable / Constant / Parameter / Field | ⌥⌘V / ⌥⌘C / ⌥⌘P / ⌥⌘F | Ctrl+Alt+V / C / P / F |
| Inline | ⌥⌘N | Ctrl+Alt+N |
| Rename | ⇧F6 | Shift+F6 |
| Move | F6 | F6 |
| Change Signature | ⌘F6 | Ctrl+F6 |
| Refactor This (lista wszystkich) | ⌃T | Ctrl+Alt+Shift+T |
| Generate | ⌘N | Alt+Insert |
| Find Usages | ⌥F7 | Alt+F7 |
| cofnij | ⌘Z | Ctrl+Z |

W Rider z układem Visual Studio polecenia refaktoryzacji zaczynają się od Ctrl+R.

Pętla pokazu dla każdego kroku:

1. Pokaż zapach w `start` (sekcja "Co widzimy" w przewodniku).
2. Wykonaj ruch w IDE, najlepiej automatyczną refaktoryzacją ze skrótem z przewodnika.
3. `scripts/warsztat.sh --lang cs test mM/sNN`, czyli zielony test.
4. Jedno zdanie komentarza ("Co powiedzieć").
5. Jeśli coś się rozjedzie albo brakuje czasu: `next` wstawia gotowy następny krok i pokazuje, co się zmieniło. Skrypt pamięta język i ostatnią scenę, więc wystarczy samo `scripts/warsztat.sh next`.

Diff jest kolorowy w terminalu (git diff). Jeśli zainstalujesz `delta` (`brew install git-delta`), skrypt użyje go automatycznie: dostaniesz podświetlanie składni C# i numery linii, co dobrze wygląda na rzutniku.

W Rider wygodnie jest uruchamiać test sceny z gutter (ikona przy klasie `SNNEquivalenceTest`) albo z okna Unit Tests i powtarzać ostatnie uruchomienie skrótem.

## Reguły biznesowe CineLegacy

Wszystkie sceny korzystają z tych samych reguł i liczb, więc wyniki w różnych modułach są spójne.

| Reguła | Wartość |
|---|---|
| Cena bazowa formatu | 2D = 25.00, 3D = 32.00, IMAX = 40.00 |
| Zniżka wg typu biletu | normalny 0%, student 25%, senior 30%, dziecko 40% |
| Seans poranny (start przed 12:00) | -5.00 od ceny biletu po zniżce |
| Miejsce VIP (rząd od progu sali, zwykle 10+) | +10.00 |
| Okulary 3D (seans 3D, klient bez własnych) | +3.00 |
| Opłata rezerwacyjna online | 2.00 za bilet, nie podlega zwrotowi |
| Grupa 10+ biletów | -10% sumy biletów (przed opłatami) |
| Program lojalnościowy | 1 punkt za każde pełne 10.00 za bilety, 100 pkt = darmowy bilet 2D |
| Statusy rezerwacji | NEW → PAID → USED, NEW → EXPIRED (15 min), NEW/PAID → CANCELLED |
| Zwrot | 24h+ przed seansem 100%, mniej 50%, po starcie 0; potrącenie 3.00 |
| Rozliczenie z dystrybutorem | tydzień 1: 50%, tydzień 2: 40%, dalej 35%; minimum 500.00 |
| VAT | bilety 8%, bar 23% |

Filmy w przykładach: "Diuna" (IMAX, wieczór), "Kraina Lodu" (3D, rano), "Amator" (2D).

## Stary system i golden master

`Legacy/CinemaManager` to "serce" starego systemu. Ma kody `int` i `string`, tablice `object?[]` jako rekordy, statyczną "bazę", maile wysyłane z logiki biznesowej, `double` na pieniądze i zagnieżdżone warunki. Z niego wycięto większość scen. Ten sam kod jest też materiałem kampanii God Class (moduł 7) Branch by Abstraction i Strangler Fig (moduł 8) oraz podziału na moduły (moduł 9).

`CinemaManagerGoldenMasterTest` odtwarza "jeden dzień kina" i porównuje pełny wektor zachowania z plikiem `src/test/resources/workshop/cinema-manager.approved.txt`. Wektor obejmuje wyniki wywołań, maile, SMS-y, obciążenia i zwroty na bramce płatności, raport dzienny i rozliczenia. Warto go pokazać na początku modułu 2 jako punkt odniesienia dla całego warsztatu. Plik zatwierdzonego wyniku jest wspólny dla Javy, C# i TypeScript - wszystkie trzy wersje starego systemu dają identyczny wektor zachowania.

```bash
cd csharp && dotnet test tests/Training.Workshop.Tests --filter "FullyQualifiedName~CinemaManagerGoldenMasterTest"
```

## Materiały

Całą teorię zawiera jedna [prezentacja](../slajdy/refaktoryzacja-kodu-legacy-slajdy.html). Moduł 1 (wprowadzenie do kodu legacy) jest wyłącznie na slajdach.

| Moduł | Przewodnik | Zadania dla uczestników | Namespace |
|---|---|---|---|
| 2. Testy jako siatka bezpieczeństwa | [przewodnik](przewodnik/02-testy-jako-siatka-bezpieczenstwa.html) | `md/warsztat-csharp/zadania/02-testy-jako-siatka-bezpieczenstwa.md` | `Training.Workshop.M2` |
| 3. Zasady dobrego projektowania | [przewodnik](przewodnik/03-zasady-dobrego-projektowania.html) | `md/warsztat-csharp/zadania/03-zasady-dobrego-projektowania.md` | `Training.Workshop.M3` |
| 4. Podstawowe refaktoryzacje | [przewodnik](przewodnik/04-podstawowe-refaktoryzacje.html) | `md/warsztat-csharp/zadania/04-podstawowe-refaktoryzacje.md` | `Training.Workshop.M4` |
| 5. Refaktoryzacje hierarchii klas | [przewodnik](przewodnik/05-refaktoryzacje-hierarchii-klas.html) | `md/warsztat-csharp/zadania/05-refaktoryzacje-hierarchii-klas.md` | `Training.Workshop.M5` |
| 6. Refaktoryzacje do wzorców projektowych | [przewodnik](przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.html) | `md/warsztat-csharp/zadania/06-refaktoryzacje-do-wzorcow-projektowych.md` | `Training.Workshop.M6` |
| 7. Zaawansowane refaktoryzacje | [przewodnik](przewodnik/07-zaawansowane-refaktoryzacje.html) | `md/warsztat-csharp/zadania/07-zaawansowane-refaktoryzacje.md` | `Training.Workshop.M7` |
| 8. Strategie i dobre praktyki | [przewodnik](przewodnik/08-strategie-i-dobre-praktyki.html) | `md/warsztat-csharp/zadania/08-strategie-i-dobre-praktyki.md` | `Training.Workshop.M8` |
| 9. Od monolitu spaghetti do modularnego monolitu | [przewodnik](przewodnik/09-od-monolitu-do-modulow.html) | `md/warsztat-csharp/zadania/09-od-monolitu-do-modulow.md` | `Training.Workshop.M9` |

Pliki z zadaniami zawierają treść, podpowiedź i warunek ukończenia, bez rozwiązań. Można je rozdać uczestnikom.

## Macierz pokrycia tematów

Każda scena odsyła do slajdów, które ilustruje. Numer slajdu to numer modułu i punktu programu szkolenia.

### Moduł 2. Testy jako siatka bezpieczeństwa

| Scena | Tytuł | Temat ze slajdów | Kroki |
|---|---|---|---|
| [m2/s01](przewodnik/02-testy-jako-siatka-bezpieczenstwa.html#scena-s01-obiekty-zastepcze-stub-fake-spy-i-mock) | Obiekty zastępcze - stub, fake, spy i mock | 2.5. Cztery role w jednym teście; 2.5. Za dużo mocków blokuje refaktoryzację | 3 |
| [m2/s02](przewodnik/02-testy-jako-siatka-bezpieczenstwa.html#scena-s02-pokrycie-kodu-pelne-linie-pominieta-galaz-i-slabe-asercje) | Pokrycie kodu - pełne linie, pominięta gałąź i słabe asercje | 2.6. Pokrycie kodu (Code Coverage): wykonane nie znaczy sprawdzone; 2.6. Pokrycie wskazuje luki, a nie jakość testów | 3 |

### Moduł 3. Zasady dobrego projektowania

| Scena | Tytuł | Temat ze slajdów | Kroki |
|---|---|---|---|
| [m3/s01](przewodnik/03-zasady-dobrego-projektowania.html#scena-s01-dry-jedna-wiedza-dwie-reprezentacje) | DRY - jedna wiedza, dwie reprezentacje | 3.1. DRY dotyczy wiedzy, a nie tekstu | 4 |
| [m3/s02](przewodnik/03-zasady-dobrego-projektowania.html#scena-s02-podobienstwo-to-nie-duplikacja) | Podobieństwo to nie duplikacja | 3.1. Podobny kod to jeszcze nie ta sama wiedza | 3 |
| [m3/s03](przewodnik/03-zasady-dobrego-projektowania.html#scena-s03-falszywa-abstrakcja-z-flagami) | Fałszywa abstrakcja z flagami | 3.1. Podobny kod to jeszcze nie ta sama wiedza | 2 |
| [m3/s04](przewodnik/03-zasady-dobrego-projektowania.html#scena-s04-dry-w-testach-i-niezalezna-wyrocznia) | DRY w testach i niezależna wyrocznia | 3.1. DRY dotyczy wiedzy, a nie tekstu | 2 |
| [m3/s05](przewodnik/03-zasady-dobrego-projektowania.html#scena-s05-kiss-zlozonosc-wprowadzona-kontra-istotna) | KISS - złożoność wprowadzona kontra istotna | 3.1. KISS: najprostsze rozwiązanie, które jest poprawne | 2 |
| [m3/s06](przewodnik/03-zasady-dobrego-projektowania.html#scena-s06-yagni-silnik-regul-dla-dwoch-regul) | YAGNI - silnik reguł dla dwóch reguł | 3.1. YAGNI: buduj dla dzisiejszej potrzeby | 3 |
| [m3/s07](przewodnik/03-zasady-dobrego-projektowania.html#scena-s07-srp-raport-dla-dwoch-aktorow) | SRP - raport dla dwóch aktorów | 3.2. SRP: jeden aktor, jeden powód zmiany | 3 |
| [m3/s08](przewodnik/03-zasady-dobrego-projektowania.html#scena-s08-ocp-na-wybranej-osi-formaty-seansu) | OCP na wybranej osi - formaty seansu | 3.2. OCP: zamknij kod na jedną, wybraną oś zmian | 3 |
| [m3/s09](przewodnik/03-zasady-dobrego-projektowania.html#scena-s09-lsp-i-test-kontraktowy) | LSP i test kontraktowy | 3.2. LSP: podtyp dotrzymuje obietnic typu bazowego | 2 |
| [m3/s10](przewodnik/03-zasady-dobrego-projektowania.html#scena-s10-isp-z-perspektywy-klienta) | ISP z perspektywy klienta | 3.2. ISP: interfejs według roli klienta | 2 |
| [m3/s11](przewodnik/03-zasady-dobrego-projektowania.html#scena-s11-dip-kierunek-zaleznosci-kontra-przeplyw-sterowania) | DIP - kierunek zależności kontra przepływ sterowania | 3.2. DIP: reguły biznesowe nie importują techniki | 3 |
| [m3/s12](przewodnik/03-zasady-dobrego-projektowania.html#scena-s12-clean-architecture-use-case-dane-na-granicy-composition-root) | Clean Architecture - use case, dane na granicy, composition root | 3.4. Przykład: kontroler, który robił wszystko; 9.4. Dwa typowe błędy w podziale na warstwy | 4 |
| [m3/s13](przewodnik/03-zasady-dobrego-projektowania.html#scena-s13-automatyczna-ochrona-granicy-i-diagnostyka-spojnosci) | Automatyczna ochrona granicy i diagnostyka spójności | 3.3. Ukryj decyzję, która może się zmienić; 3.4. Popularne podejścia mają ten sam rdzeń | 2 |
| [m3/s14](przewodnik/03-zasady-dobrego-projektowania.html#scena-s14-wzorzec-jako-decyzja-odwracalna) | Wzorzec jako decyzja odwracalna | 3.5. Wzorzec jako kierunek refaktoryzacji; 6. Kiedy wzorzec się nie opłaca | 3 |
| [m3/s15](przewodnik/03-zasady-dobrego-projektowania.html#scena-s15-inwarianty-w-modelu-domeny) | Inwarianty w modelu domeny | 3.3. Ukryj decyzję, która może się zmienić; 9.4. Dwa typowe błędy w podziale na warstwy | 2 |
| [m3/s16](przewodnik/03-zasady-dobrego-projektowania.html#scena-s16-sprzezenie-protokolu-ukryta-kolejnosc-wywolan) | Sprzężenie protokołu - ukryta kolejność wywołań | 3.3. Ukryj decyzję, która może się zmienić | 2 |

### Moduł 4. Podstawowe refaktoryzacje

| Scena | Tytuł | Temat ze slajdów | Kroki |
|---|---|---|---|
| [m4/s00](przewodnik/04-podstawowe-refaktoryzacje.html#scena-s00-test-charakterystyki-przed-pierwsza-zmiana) | Test charakterystyki przed pierwszą zmianą | 2.7. Test charakteryzujący zapisuje, co kod robi dziś; 2.7. Determinizm i dobór przypadków | 2 |
| [m4/s01](przewodnik/04-podstawowe-refaktoryzacje.html#scena-s01-rename-nazwy-ktore-zyja-poza-c) | Rename - nazwy, które żyją poza C# | 4.4. Zmiana nazwy (Rename) | 3 |
| [m4/s02](przewodnik/04-podstawowe-refaktoryzacje.html#scena-s02-extract-variable-dla-zlozonego-wyrazenia-ceny) | Extract Variable dla złożonego wyrażenia ceny | 4.2. Wyodrębnienie zmiennej (Extract Variable) | 3 |
| [m4/s03](przewodnik/04-podstawowe-refaktoryzacje.html#scena-s03-stale-z-nazwa-zamiast-magicznych-liczb) | Stałe z nazwą zamiast magicznych liczb | 4.2. Wyodrębnienie stałej (Extract Constant); 4.10. Nazwane stałe zamiast magicznych liczb (Replace Magic Numbers with Named Constants) | 3 |
| [m4/s04](przewodnik/04-podstawowe-refaktoryzacje.html#scena-s04-extract-method-przeplyw-danych-i-wiele-wyjsc) | Extract Method - przepływ danych i wiele wyjść | 4.1. Wyodrębnienie metody (Extract Method) | 3 |
| [m4/s05](przewodnik/04-podstawowe-refaktoryzacje.html#scena-s05-inline-variable-liczba-i-moment-ewaluacji) | Inline Variable - liczba i moment ewaluacji | 4.3. Wklejenie zmiennej (Inline Variable) | 3 |
| [m4/s06](przewodnik/04-podstawowe-refaktoryzacje.html#scena-s06-inline-method-i-nadpisanie-w-podklasie) | Inline Method i nadpisanie w podklasie | 4.3. Wklejenie metody (Inline Method) | 2 |
| [m4/s07](przewodnik/04-podstawowe-refaktoryzacje.html#scena-s07-move-method-feature-envy-i-pulapka-przeciazenia) | Move Method - Feature Envy i pułapka przeciążenia | 4.5. Przeniesienie metody (Move Method) | 2 |
| [m4/s08](przewodnik/04-podstawowe-refaktoryzacje.html#scena-s08-move-field-prog-vip-nalezy-do-sali) | Move Field - próg VIP należy do sali | 4.5. Przeniesienie pola (Move Field) | 3 |
| [m4/s09](przewodnik/04-podstawowe-refaktoryzacje.html#scena-s09-extract-class-klient-platnosc-i-klasa-worek) | Extract Class - klient, płatność i klasa-worek | 4.6. Wyodrębnienie klasy (Extract Class); 9.2. Granica metody i klasy: gdzie kończy się odpowiedzialność | 3 |
| [m4/s10](przewodnik/04-podstawowe-refaktoryzacje.html#scena-s10-encapsulate-field-status-ktory-kazdy-moze-nadpisac) | Encapsulate Field - status, który każdy może nadpisać | 4.7. Hermetyzacja pola (Encapsulate Field) | 3 |
| [m4/s11](przewodnik/04-podstawowe-refaktoryzacje.html#scena-s11-encapsulate-collection-trzy-kontrakty-listy-miejsc) | Encapsulate Collection - trzy kontrakty listy miejsc | 4.8. Hermetyzacja kolekcji (Encapsulate Collection) | 3 |
| [m4/s12](przewodnik/04-podstawowe-refaktoryzacje.html#scena-s12-encapsulate-conditional-czy-przysluguje-zwrot) | Encapsulate Conditional - czy przysługuje zwrot | 4.9. Hermetyzacja warunku (Encapsulate Conditional) | 3 |

### Moduł 5. Refaktoryzacje hierarchii klas

| Scena | Tytuł | Temat ze slajdów | Kroki |
|---|---|---|---|
| [m5/s01](przewodnik/05-refaktoryzacje-hierarchii-klas.html#scena-s01-pull-up-method-najpierw-ujednolicic-ciala) | Pull Up Method - najpierw ujednolicić ciała | 5.1. Przeniesienie metody w górę (Pull Up Method) | 3 |
| [m5/s02](przewodnik/05-refaktoryzacje-hierarchii-klas.html#scena-s02-pull-up-field-to-samo-znaczenie-typ-i-cykl-zycia) | Pull Up Field - to samo znaczenie, typ i cykl życia | 5.1. Przeniesienie pola w górę (Pull Up Field) | 3 |
| [m5/s03](przewodnik/05-refaktoryzacje-hierarchii-klas.html#scena-s03-push-down-methodfield-i-asymetria-przesuniec) | Push Down Method/Field i asymetria przesunięć | 5.2. Przeniesienie w dół (Push Down Method / Field) | 3 |
| [m5/s04](przewodnik/05-refaktoryzacje-hierarchii-klas.html#scena-s04-extract-superclass-seans-i-wynajem-sali) | Extract Superclass - seans i wynajem sali | 5.3. Wyodrębnienie klasy bazowej (Extract Superclass) | 3 |
| [m5/s05](przewodnik/05-refaktoryzacje-hierarchii-klas.html#scena-s05-extract-subclass-premiera-z-gosciem) | Extract Subclass - premiera z gościem | 5.4. Wyodrębnienie podklasy (Extract Subclass) | 4 |
| [m5/s06](przewodnik/05-refaktoryzacje-hierarchii-klas.html#scena-s06-extract-interface-rola-koszyka-i-metoda-domyslna) | Extract Interface - rola koszyka i metoda domyślna | 5.5. Wyodrębnienie interfejsu (Extract Interface) | 3 |
| [m5/s07](przewodnik/05-refaktoryzacje-hierarchii-klas.html#scena-s07-collapse-hierarchy-sala-imax) | Collapse Hierarchy - sala IMAX | 5.6. Spłaszczenie hierarchii (Collapse Hierarchy) | 3 |
| [m5/s08](przewodnik/05-refaktoryzacje-hierarchii-klas.html#scena-s08-replace-inheritance-with-composition-licznik-klikniec) | Replace Inheritance with Composition - licznik kliknięć | 5.7. Kompozycja zamiast dziedziczenia (Replace Inheritance with Composition) | 2 |
| [m5/s09](przewodnik/05-refaktoryzacje-hierarchii-klas.html#scena-s09-overriding-a-overloading-pulapka-po-extract-superclass) | Overriding a overloading - pułapka po Extract Superclass | 5. Pułapki języka: kto wybiera metodę i kiedy | 2 |
| [m5/s10](przewodnik/05-refaktoryzacje-hierarchii-klas.html#scena-s10-ukrywanie-pol-i-metod-static) | Ukrywanie pól i metod static | 5. Pułapki języka: kto wybiera metodę i kiedy | 2 |
| [m5/s11](przewodnik/05-refaktoryzacje-hierarchii-klas.html#scena-s11-konstruktor-wolajacy-metode-nadpisywalna) | Konstruktor wołający metodę nadpisywalną | 5. Pułapki języka: konstruktor i zamknięta hierarchia | 2 |
| [m5/s12](przewodnik/05-refaktoryzacje-hierarchii-klas.html#scena-s12-generyki-i-metody-bridge) | Generyki i metody bridge | 5. Pułapki języka: konstruktor i zamknięta hierarchia | 2 |
| [m5/s13](przewodnik/05-refaktoryzacje-hierarchii-klas.html#scena-s13-hierarchie-sealed-i-wyczerpujacy-switch) | Hierarchie sealed i wyczerpujący switch | 5. Pułapki języka: konstruktor i zamknięta hierarchia | 3 |
| [m5/s14](przewodnik/05-refaktoryzacje-hierarchii-klas.html#scena-s14-wspoldzielenie-implementacji-a-podtypowanie) | Współdzielenie implementacji a podtypowanie | 5. Dziedziczenie to obietnica, a nie sposób na wspólny kod; 5.7. Kompozycja: co się przy tym zmienia | 2 |
| [m5/s15](przewodnik/05-refaktoryzacje-hierarchii-klas.html#scena-s15-zgodnosc-binarna-refleksja-i-adnotacje) | Zgodność binarna, refleksja i adnotacje | 5. Hierarchia bywa formatem danych i publicznym API | 4 |
| [m5/s16](przewodnik/05-refaktoryzacje-hierarchii-klas.html#scena-s16-serializacja-i-proxy-hierarchia-jako-format-danych) | Serializacja i proxy - hierarchia jako format danych | 5. Hierarchia bywa formatem danych i publicznym API | 3 |

### Moduł 6. Refaktoryzacje do wzorców projektowych

| Scena | Tytuł | Temat ze slajdów | Kroki |
|---|---|---|---|
| [m6/s01](przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.html#scena-s01-replace-conditional-logic-with-strategy-polityka-znizek) | Replace Conditional Logic with Strategy - polityka zniżek | 6.1. Strategia (Replace Conditional Logic with Strategy): sygnał w kodzie | 3 |
| [m6/s02](przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.html#scena-s02-replace-conditional-with-polymorphism-rodzaj-seansu) | Replace Conditional with Polymorphism - rodzaj seansu | 6.2. Polimorfizm zamiast instrukcji warunkowej (Replace Conditional with Polymorphism) | 3 |
| [m6/s03](przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.html#scena-s03-replace-type-code-with-class-format-jako-typ) | Replace Type Code with Class - format jako typ | 6.3. Klasa zamiast kodu typu (Replace Type Code with Class) | 3 |
| [m6/s04](przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.html#scena-s04-encapsulate-classes-with-factory-bilety) | Encapsulate Classes with Factory - bilety | 6.5. Ukrycie klas za Fabryką (Encapsulate Classes with Factory) | 3 |
| [m6/s05](przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.html#scena-s05-extract-factory-class-tworzenie-rezerwacji) | Extract Factory Class - tworzenie rezerwacji | 6.5. Wyodrębnienie klasy fabryki (Extract Factory Class) | 3 |
| [m6/s06](przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.html#scena-s06-encapsulate-composite-with-builder-repertuar-dnia) | Encapsulate Composite with Builder - repertuar dnia | 6.4. Budowniczy dla struktury złożonej (Encapsulate Composite with Builder) | 3 |
| [m6/s07](przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.html#scena-s07-move-embellishment-to-decorator-dodatki-do-biletu) | Move Embellishment to Decorator - dodatki do biletu | 6.6. Dekorator dla dodatków (Move Embellishment to Decorator) | 3 |
| [m6/s08](przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.html#scena-s08-replace-state-altering-conditionals-with-state-status-rezerwacji) | Replace State-Altering Conditionals with State - status rezerwacji | 6.7. Stan: wynik | 3 |
| [m6/s09](przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.html#scena-s09-replace-hard-coded-notifications-with-observer-po-oplaceniu) | Replace Hard-coded Notifications with Observer - po opłaceniu | 6.8. Obserwator (Replace Hard-coded Notifications with Observer) | 3 |
| [m6/s10](przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.html#scena-s10-replace-implicit-tree-with-composite-zestawy-baru) | Replace Implicit Tree with Composite - zestawy baru | 6.9. Kompozyt zamiast ukrytego drzewa (Replace Implicit Tree with Composite) | 3 |
| [m6/s11](przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.html#scena-s11-transparent-vs-safe-composite-add-na-lisciu) | Transparent vs Safe Composite - add() na liściu | 6.9. Kompozyt przezroczysty czy bezpieczny | 2 |
| [m6/s12](przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.html#scena-s12-replace-onemany-distinctions-with-composite-zwroty) | Replace One/Many Distinctions with Composite - zwroty | 6.13 i 6.16. Jeden lub wiele (Replace Distinctions with Composite) oraz wyodrębnienie Kompozytu (Extract Composite) | 3 |
| [m6/s13](przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.html#scena-s13-extract-composite-kontenery-programu) | Extract Composite - kontenery programu | 6.13 i 6.16. Jeden lub wiele (Replace Distinctions with Composite) oraz wyodrębnienie Kompozytu (Extract Composite) | 2 |
| [m6/s14](przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.html#scena-s14-unify-interfaces-with-adapter-dwie-bramki-platnosci) | Unify Interfaces with Adapter - dwie bramki płatności | 6.10. Adapter (Unify Interfaces with Adapter) | 3 |
| [m6/s15](przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.html#scena-s15-replace-conditional-dispatcher-with-command-konsola-kasjera) | Replace Conditional Dispatcher with Command - konsola kasjera | 6.11. Polecenie (Replace Conditional Dispatcher with Command) | 3 |
| [m6/s16](przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.html#scena-s16-form-template-method-raporty-csv-i-html) | Form Template Method - raporty CSV i HTML | 6.12. Metoda szablonowa (Apply Template Method) | 2 |
| [m6/s17](przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.html#scena-s17-limit-instantiation-with-singleton-cennik) | Limit Instantiation with Singleton - cennik | 6.14. Ograniczenie liczby instancji (Limit Instantiation with Singleton); 6.14. Usunięcie Singletona (Inline Singleton) | 3 |
| [m6/s18](przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.html#scena-s18-move-accumulation-to-collecting-parameter-ostrzezenia-walidacji) | Move Accumulation to Collecting Parameter - ostrzeżenia walidacji | 6.15. Parametr zbierający (Move Accumulation to Collecting Parameter) | 3 |
| [m6/s19](przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.html#scena-s19-visitor-i-macierz-zmian-pozycje-zamowienia) | Visitor i macierz zmian - pozycje zamówienia | 6.15. Odwiedzający albo hierarchia `sealed` i `switch` | 3 |
| [m6/s20](przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.html#scena-s20-mapa-decyzji-jedna-tabela-dwie-struktury-docelowe) | Mapa decyzji - jedna tabela, dwie struktury docelowe | 6. Najpierw rodzaj zmienności, potem wzorzec | 3 |

### Moduł 7. Zaawansowane refaktoryzacje

| Scena | Tytuł | Temat ze slajdów | Kroki |
|---|---|---|---|
| [m7/s01](przewodnik/07-zaawansowane-refaktoryzacje.html#scena-s01-break-dependencies-seam-dla-zadania-przypomnien) | Break Dependencies - seam dla zadania przypomnień | 7.1. Rozerwanie zależności (Break Dependencies); 2.8. Rozrywanie zależności (Dependency Breaking): po zmianie | 4 |
| [m7/s02](przewodnik/07-zaawansowane-refaktoryzacje.html#scena-s02-extract-method-object-wycena-zamowienia-grupowego) | Extract Method Object - wycena zamówienia grupowego | 7.2. Obiekt metody (Extract Method Object) | 3 |
| [m7/s03](przewodnik/07-zaawansowane-refaktoryzacje.html#scena-s03-break-responsibilities-walidacja-wycena-powiadomienie) | Break Responsibilities - walidacja, wycena, powiadomienie | 7.3. Podział odpowiedzialności (Break Responsibilities); 9.2. Granica metody i klasy: gdzie kończy się odpowiedzialność | 3 |
| [m7/s04](przewodnik/07-zaawansowane-refaktoryzacje.html#scena-s04-remove-duplication-rabat-grupowy-w-kasie-i-w-sklepie) | Remove Duplication - rabat grupowy w kasie i w sklepie | 7.4. Usunięcie powtórzeń (Remove Duplication) | 3 |
| [m7/s05](przewodnik/07-zaawansowane-refaktoryzacje.html#scena-s05-break-method-repertuar-dnia) | Break Method - repertuar dnia | 7.5. Podział długiej metody (Break Method) | 3 |
| [m7/s06](przewodnik/07-zaawansowane-refaktoryzacje.html#scena-s06-introduce-parameter-object-termin-seansu) | Introduce Parameter Object - termin seansu | 7.6. Obiekt parametrów (Introduce Parameter Object) | 3 |
| [m7/s07](przewodnik/07-zaawansowane-refaktoryzacje.html#scena-s07-remove-arrowhead-antipattern-bramka-rezerwacji) | Remove Arrowhead Antipattern - bramka rezerwacji | 7.7. Spłaszczenie „strzałki” (Remove Arrowhead Antipattern) | 3 |
| [m7/s08](przewodnik/07-zaawansowane-refaktoryzacje.html#scena-s08-introduce-design-by-contract-checks-pula-miejsc) | Introduce Design by Contract Checks - pula miejsc | 7.8. Kontrole kontraktu (Introduce Design by Contract Checks) | 2 |
| [m7/s09](przewodnik/07-zaawansowane-refaktoryzacje.html#scena-s09-remove-double-negative-wstep-do-strefy-vip) | Remove Double Negative - wstęp do strefy VIP | 7.9. Usunięcie podwójnego zaprzeczenia (Remove Double Negative) | 3 |
| [m7/s10](przewodnik/07-zaawansowane-refaktoryzacje.html#scena-s10-remove-boolean-method-parameters-migracja-api) | Remove Boolean Method Parameters - migracja API | 7.11. Koniec z flagami w parametrach (Remove Boolean Method Parameters) | 4 |
| [m7/s11](przewodnik/07-zaawansowane-refaktoryzacje.html#scena-s11-remove-middle-man-fasada-kina) | Remove Middle Man - fasada kina | 7.12. Usunięcie pośrednika (Remove Middle Man) | 3 |
| [m7/s12](przewodnik/07-zaawansowane-refaktoryzacje.html#scena-s12-return-asap-wyszukiwanie-wolnego-miejsca) | Return ASAP - wyszukiwanie wolnego miejsca | 7.13. Natychmiastowy zwrot wyniku (Return ASAP) | 2 |
| [m7/s13](przewodnik/07-zaawansowane-refaktoryzacje.html#scena-s13-remove-god-class-kampania-na-kopii-cinemamanager) | Remove God Class - kampania na kopii CinemaManager | 7.10. Rozbicie klasy, która robi wszystko (Remove God Classes) | 4 |
| [m7/s14](przewodnik/07-zaawansowane-refaktoryzacje.html#scena-s14-refaktoryzacja-a-zmiana-kontraktu-zwrot-na-bigdecimal) | Refaktoryzacja a zmiana kontraktu - zwrot na BigDecimal | 2.1. Refaktoryzacja a inne rodzaje zmian | 3 |
| [m7/s15](przewodnik/07-zaawansowane-refaktoryzacje.html#scena-s15-wektor-obserwowalnego-zachowania-platnosc-za-bilety) | Wektor obserwowalnego zachowania - płatność za bilety | 2.1. Zachowanie widoczne z zewnątrz to więcej niż wynik metody | 3 |

### Moduł 8. Strategie i dobre praktyki

| Scena | Tytuł | Temat ze slajdów | Kroki |
|---|---|---|---|
| [m8/s01](przewodnik/08-strategie-i-dobre-praktyki.html#scena-s01-branch-by-abstraction-na-cenniku-z-cinemamanager) | Branch by Abstraction na cenniku z CinemaManager | 8.1. Gałąź w kodzie (Branch by Abstraction) | 4 |
| [m8/s02](przewodnik/08-strategie-i-dobre-praktyki.html#scena-s02-strangler-fig-fasada-ktora-przejmuje-sciezki) | Strangler Fig - fasada, która przejmuje ścieżki | 8.1. Figowiec dusiciel (Strangler Fig) | 4 |
| [m8/s03](przewodnik/08-strategie-i-dobre-praktyki.html#scena-s03-rownolegla-weryfikacja-shadow-kalkulatora-cen) | Równoległa weryfikacja (shadow) kalkulatora cen | 8.1. Weryfikacja w cieniu (Parallel Run) | 4 |
| [m8/s04](przewodnik/08-strategie-i-dobre-praktyki.html#scena-s04-granice-trybu-shadow-efekty-uboczne) | Granice trybu shadow - efekty uboczne | 8.1. Weryfikacja w cieniu (Parallel Run) | 3 |
| [m8/s05](przewodnik/08-strategie-i-dobre-praktyki.html#scena-s05-boy-scout-rule-mala-poprawa-i-jej-naduzycie) | Boy Scout Rule - mała poprawa i jej nadużycie | 8.2. Zasada harcerza (Boy Scout Rule) | 2 |
| [m8/s06](przewodnik/08-strategie-i-dobre-praktyki.html#scena-s06-seria-malych-zmian-gotowych-do-przegladu) | Seria małych zmian gotowych do przeglądu | 8.3. Małe zestawy zmian: jedna intencja | 3 |
| [m8/s07](przewodnik/08-strategie-i-dobre-praktyki.html#scena-s07-adr-i-wykonywalny-model-decyzji) | ADR i wykonywalny model decyzji | 8.4. Zapis decyzji (ADR) i dokumentacja, która nie kłamie | 2 |
| [m8/s08](przewodnik/08-strategie-i-dobre-praktyki.html#scena-s08-bramka-kompilatora-nullable-i-ostrzezenia-jako-bledy) | Bramka kompilatora - nullable i ostrzeżenia jako błędy | 8.5. Bramki jakości w starym kodzie: stan bazowy i zapadka | 3 |
| [m8/s09](przewodnik/08-strategie-i-dobre-praktyki.html#scena-s09-codemod-na-api-kompilatora-roslyn) | Codemod na API kompilatora Roslyn | 8.5. Każde narzędzie dowodzi czegoś innego | 3 |
| [m8/s10](przewodnik/08-strategie-i-dobre-praktyki.html#scena-s10-minimalna-bramka-jakosci-jako-kod) | Minimalna bramka jakości jako kod | 8.5. Bramki jakości w starym kodzie: stan bazowy i zapadka | 4 |
| [m8/s11](przewodnik/08-strategie-i-dobre-praktyki.html#scena-s11-jawna-polityka-wdrozenia-etapowego) | Jawna polityka wdrożenia etapowego | 8.6. Wdrożenie etapowe to jawna polityka | 3 |
| [m8/s12](przewodnik/08-strategie-i-dobre-praktyki.html#scena-s12-expand-and-contract-format-danych-rezerwacji) | Expand and contract - format danych rezerwacji | 8.6. Zmiana danych: rozszerz i zwęź (Expand and Contract) | 4 |
| [m8/s13](przewodnik/08-strategie-i-dobre-praktyki.html#scena-s13-dokumentacja-zywa-kontra-historyczna) | Dokumentacja żywa kontra historyczna | 8.4. Zapis decyzji (ADR) i dokumentacja, która nie kłamie | 2 |

### Moduł 9. Od monolitu spaghetti do modularnego monolitu

| Scena | Tytuł | Temat ze slajdów | Kroki |
|---|---|---|---|
| [m9/s01](przewodnik/09-od-monolitu-do-modulow.html#scena-s01-pakiety-wedlug-modulow-zamiast-warstw-technicznych) | Pakiety według modułów zamiast warstw technicznych | 9.3. Pakiety według biznesu, a nie według techniki; 9.3. API modułu mówi, co zrobić, a nie jak zapisać | 3 |
| [m9/s02](przewodnik/09-od-monolitu-do-modulow.html#scena-s02-jedna-baza-danych-jeden-wlasciciel-tabeli) | Jedna baza danych, jeden właściciel tabeli | 9.6. Jedna baza danych też potrzebuje granic; 9.6. Wzorce modularności przy jednej bazie | 3 |
| [m9/s03](przewodnik/09-od-monolitu-do-modulow.html#scena-s03-konteksty-ograniczone-trzy-znaczenia-slowa-seans) | Konteksty ograniczone - trzy znaczenia słowa „seans” | 9.5. Kontekst ograniczony: gdzie słowo ma jedno znaczenie; 9.5. Mapa kontekstów: kto od kogo zależy | 3 |
| [m9/s04](przewodnik/09-od-monolitu-do-modulow.html#scena-s04-agregat-i-granica-transakcji-miejsce-sprzedane-raz) | Agregat i granica transakcji - miejsce sprzedane raz | 9.2. Granica metody i klasy: gdzie kończy się odpowiedzialność; 9.7. Agregat wyznacza granicę transakcji | 3 |
| [m9/s05](przewodnik/09-od-monolitu-do-modulow.html#scena-s05-zdarzenia-domenowe-i-skrzynka-nadawcza) | Zdarzenia domenowe i skrzynka nadawcza | 9.8. Zdarzenia odwracają zależność między modułami; 9.8. Skrzynka nadawcza: nie zgub zdarzenia i nie policz go dwa razy | 3 |
| [m9/s06](przewodnik/09-od-monolitu-do-modulow.html#scena-s06-kampania-cinelegacy-jako-modularny-monolit) | Kampania: CineLegacy jako modularny monolit | 9.9. CineLegacy krok po kroku; 7.10. Rozbicie klasy, która robi wszystko (Remove God Classes) | 4 |
