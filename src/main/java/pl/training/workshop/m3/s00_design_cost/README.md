# m3/s00 – Trzy projekty o tym samym wyniku: ile kosztuje zmiana stawki VAT

**Slajdy:** 3 (bez numeru) – Projekt programu a koszt zmiany
**Technika:** porównanie projektów według kosztu następnej zmiany; Extract Class (Fowler) jako droga z A do B
**Kod:** `start/` (projekt A), `step1/` (projekt B), `step2/` (projekt C) · kontrakt (nie zmieniaj): `SalesDocuments`, `Line`, `Category`, konstruktor `Shop()`
**Test:** `scripts/warsztat.sh test m3/s00` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Projekt programu to podział kodu na części i decyzje o tym, co każda część wie i od czego zależy. Ten sam program da się zaprojektować na wiele sposobów, które dają identyczne wyniki. Projekty różnią się kosztem **następnej** zmiany:

- liczbą miejsc, które trzeba znaleźć i poprawić;
- ilością kodu do ponownego sprawdzenia;
- ryzykiem, że zmiana zepsuje coś z nią niezwiązanego.

Każda zasada z części 3 nazywa jedną przyczynę wysokiego kosztu, np. tę samą regułę zapisaną w kilku miejscach (DRY) albo zależność reguł od bazy danych (DIP). Zasada zastosowana tam, gdzie tej przyczyny nie ma, sama dodaje kod i abstrakcje, które podnoszą koszt zmiany. Dla refaktoryzacji zasady są kryterium kierunku: czy po serii kroków kod będzie tańszy w zmianie niż przed nimi.

## Sytuacja

Sklep drukuje trzy dokumenty: koszyk (kwota brutto), fakturę (netto, VAT, brutto) i paragon (kwota brutto i litera PTU). Wszystkie trzy liczą VAT według tej samej reguły: książki 5%, żywność 8%, elektronika 23%, zaokrąglenie od każdej pozycji.

Ta scena nie ma kroków „start → rozwiązanie”. Ma **trzy warianty pod jednym kontraktem**. Wszystkie przechodzą te same testy zachowania:

| wariant | projekt | gdzie jest reguła VAT |
| --- | --- | --- |
| `start` | A | w `Cart` (if/else, ułamki), `Invoice` (switch, procenty), `Receipt` (mapy stawek i liter PTU) |
| `step1` | B | w jednej klasie `TaxPolicy`; dokumenty tylko z niej korzystają |
| `step2` | C | w `TaxPolicy`, które pyta refleksyjny „silnik reguł” z konfiguracją i priorytetami |

```java
// Cart (A)                                   // Invoice (A)
if (line.category() == Category.BOOK) {       case BOOK:
    rate = new BigDecimal("0.05");                percent = 5;
```

## Kroki

To ćwiczenie myślowe, a nie seria refaktoryzacji. Różnice pokaże `scripts/warsztat.sh diff m3/s00 0 1` i `... 1 2`.

0. **Uruchom testy i przeczytaj `SalesDocumentsContractTest`.** Pięć testów zachowania przechodzi we wszystkich trzech projektach. Wynik nie pozwala ich odróżnić.
1. **Zmiana do wykonania: „stawka VAT dla książek z 5% na 8%”.** Dla każdego projektu policz, ile plików i linii trzeba zmienić i ile typów przeczytać, zanim się je znajdzie. Zapisz wyniki w tabeli przed przeczytaniem dalszej części.
   **Dlaczego:** koszt zmiany widać dopiero przy konkretnej zmianie, nie przy czytaniu kodu „na sucho”.
2. **Projekt A (`start`).** Trzy pliki i cztery poprawki: stawka w `Cart`, procent w `Invoice`, stawka i **litera PTU** w `Receipt` (książka przy 8% drukuje się z literą B). Pominięcie jednej z nich nie psuje kompilacji. Wyszukiwanie tekstu `0.05` znajdzie dwie z czterech, bo `Invoice` zapisuje stawkę jako `5`.
   **Dlaczego:** to koszt rozproszenia wiedzy (DRY, punkt 3.1).
3. **Projekt B (`step1`).** Jeden plik, jedna linia: `case BOOK -> EIGHT`. Litera PTU wynika ze stawki, więc zmienia się sama.
   **Dlaczego:** reguła ma jednego właściciela. Drogą z A do B jest Extract Class (`TaxPolicy`) i podmiana kopii po jednej (scena m3/s01a).
4. **Projekt C (`step2`).** Też jedna linia (w `BookRule`), ale żeby ją znaleźć, trzeba zrozumieć `TaxRulesConfig`, `TaxRuleEngine`, priorytety i ładowanie klas po nazwie: 11 typów zamiast 5. Literówka w nazwie klasy w konfiguracji wychodzi dopiero w czasie działania. Domyślna stawka działa tylko dzięki priorytetowi 1000.
   **Dlaczego:** **to nie jest lepszy krok po B, tylko przerost.** Zasada otwarte-zamknięte zastosowana do trzech stałych stawek dodała złożoność przypadkową (KISS, punkt 3.1) i nie obniżyła kosztu żadnej zmiany, która się zdarza.

| projekt | plików do zmiany | typów do zrozumienia | ryzyko |
| --- | --- | --- | --- |
| A | 3 (4 poprawki) | 4 | pominięta kopia, niespójne dokumenty |
| B | 1 | 5 | małe |
| C | 1 | 11 | błąd konfiguracji wychodzi w czasie działania |

## Na co uważać

- **Ten sam wynik nie znaczy ten sam projekt.** Testy zachowania przechodzą we wszystkich trzech wariantach. Różnicę pokazują dopiero miary w `CostOfChange` i ćwiczenie z krokiem 1.
- **Wiedza bywa zapisana w różnej postaci.** Litera PTU w `Receipt` to też reguła VAT, choć nie zawiera stawki. Naiwny ruch: zmienić stawkę w trzech miejscach i zapomnieć o literze. Kompilator tego nie wykryje, a paragon wydrukuje książkę przy 8% z literą C. Na sali pokaż prostszą odmianę tej pomyłki: zmień stawkę książek w `start` tylko w `Cart`. Test `invoiceAgreesWithCart` przestanie przechodzić. Bez takiego testu dokumenty rozjechałyby się po cichu.
- **Uproszczenie u właściciela reguły.** W projekcie B kusi liczenie VAT od sumy faktury. Test `vatRoundedPerLine` wykryje taki ruch: 3 × 0,10 zł żywności to 0,03 zł VAT, a nie 0,02 zł.
- **Więcej abstrakcji to nie lepiej.** Projekt C spełnia zasady „na papierze”, a jest najdroższy w czytaniu. Pytanie kontrolne poniżej.

## Testy

- `SalesDocumentsContractTest` (abstrakcyjny): pięć testów zachowania wspólnych dla wszystkich projektów (koszyk, faktura, paragon, zgodność faktury z koszykiem, zaokrąglanie od pozycji).
- `@Nested CostOfChange`: dwie **miary**, nie testy zachowania. Liczą pliki, które znają kategorię `BOOK` (3 / 1 / 1), i typy w wariancie (4 / 5 / 11). Wartości oczekiwane podaje każda podklasa przez hook.
- `StartTest`, `Step1Test`, `Step2Test` podają punkt wejścia i oczekiwane miary.

## Efekt

Uczestnik widzi, że ocena projektu to pytanie „ile kosztuje następna zmiana, która się zdarzy”, a nie „ile zasad zastosowano”. Projekt B jest celem kolejnych scen tej części. Projekt C to przestroga przed stosowaniem zasad bez przyczyny.

## Pytanie kontrolne

Projekt C ma tyle samo miejsc do zmiany stawki co projekt B. Jakie zmiany, które naprawdę zdarzają się w sklepie, są w nim droższe niż w B, a jaka zmiana musiałaby się zdarzać często, żeby silnik reguł się opłacił?
