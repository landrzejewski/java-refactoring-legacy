# Moduł 6, scena s20. Mapa decyzji - jedna tabela, dwie struktury docelowe

**Technika:** Substitute Algorithm i Extract Function, potem do wyboru: Replace Conditional Logic with Strategy (ścieżka A) albo Replace Type Code with Class z zachowaniem (ścieżka B) · **Slajd:** 6. „Rodzaj zmienności a wybór wzorca”
**Kod:** `start/ShowPricing.java` · **Test:** `scripts/warsztat.sh test m6/s20` (albo ⌃R w IntelliJ na `S20EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.md`, sekcja „Scena s20”

## Teoria

Ten sam `switch` może sygnalizować różne problemy, a każdy prowadzi do innego wzorca. Zanim wybierze się wzorzec, trzeba ustalić trzy rzeczy: **co się zmienia**, **kto wybiera wariant** i **kiedy**. Algorytm wybierany przez klienta lub konfigurację to Strategia. Zachowanie zależne od rodzaju obiektu, ustalonego przy tworzeniu, to polimorfizm albo typ z zachowaniem. Etap życia obiektu to Stan.

Punkt rozszerzenia buduje się na osi, która zmienia się najczęściej. Tę wiedzę daje historia zmian (git log, backlog), a nie wygląd kodu. Wzorzec na osi, która się nie zmienia, to czysty koszt: nowe typy, pośredniość, więcej plików do przeczytania (YAGNI).

Kiedy to przesada: gdy nie wiadomo, która oś będzie się zmieniać, albo żadna się nie zmienia, najlepsza jest prosta struktura bez nowych typów (tu krok 1). Gdy reguła zależy od obu osi naraz („IMAX we wtorek bez zniżki”), założenie o niezależnych osiach przestaje działać i zwykła tabela danych bywa czytelniejsza niż jakikolwiek wzorzec.

## Sytuacja

`ShowPricing.price(day, format)` ma tabelę cen 3 formaty x 3 rodzaje dni wpisaną w zagnieżdżone warunki:

```java
if (format.equals("2D")) {
    return Money.of(day == DayOfWeek.TUESDAY ? "17.50" : weekend ? "27.00" : "25.00");
} else if (format.equals("3D")) {
    return Money.of(day == DayOfWeek.TUESDAY ? "22.40" : weekend ? "34.00" : "32.00");
} ...
```

Z liczb nie widać, że stoją za nimi dwie reguły: cena bazowa formatu (25.00, 32.00, 40.00) i korekta dnia („tani wtorek” -30%, weekend +2.00). Zmiana zniżki wtorkowej to trzy poprawki, a nowy format to trzy liczby policzone ręcznie.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Ta scena ma **dwie ścieżki**: krok 1 jest wspólny, krok 2 to ścieżka A, a krok 3 to ścieżka B, budowana od kroku 1, nie od kroku 2. Porównaj `scripts/warsztat.sh diff m6/s20 1 2` z `scripts/warsztat.sh diff m6/s20 1 3`.

1. **Rozplecenie osi (`step1`, wspólny).** Tabelę zastępują dwie metody: `basePrice(format)` ze `switch` po formacie i `adjustForDay(day, base)` ze `switch` po dniu. `price` je składa.
   **Dlaczego:** to Substitute Algorithm i Extract Function. Zakładamy, że każda komórka to „cena bazowa po korekcie dnia”, a test całej tabeli to potwierdza. Po tym kroku widać obie osie i można zapytać, która zmienia się częściej. Jeśli nie wiemy, tu się zatrzymujemy.
2. **Ścieżka A: często zmieniają się reguły dnia (`step2`).** Interfejs `DayPolicy` (strategia), gotowe polityki i kalendarz `standard(day)` w `DayPolicies`. `ShowPricing` (kontekst) dostaje kalendarz przez konstruktor, a konstruktor bezargumentowy daje kalendarz standardowy. Format zostaje prostym `switch`.
   **Dlaczego:** nowa akcja dniowa (np. „środa seniora”) to nowa polityka i inny kalendarz, bez dotykania formatów. Test może podać własny kalendarz.
3. **Ścieżka B: często dochodzą formaty (`step3`).** Enum `Format` ze stałymi `TWO_D`, `THREE_D`, `IMAX`, ceną bazową, metodą `of(code)` (ten sam wyjątek co start) i `priceOn(day)`, do której trafia reguła dnia. `ShowPricing` tylko deleguje.
   **Dlaczego:** nowy format to jedna stała. Format z własnym wyjątkiem od reguły dnia może nadpisać `priceOn`. Reguła dnia zostaje zwykłym `switch`, bo na tej ścieżce jest stabilna.

## Na co uważać

- Nie buduj obu ścieżek naraz (Strategia dnia wewnątrz typu formatu). To podwójna ceremonia dla dwóch osi, z których co najmniej jedna jest stabilna.
- Wybór „bo ładniej” bez historii zmian to zgadywanie przyszłości.
- Reguła zależna od obu osi („IMAX we wtorek bez zniżki”) łamie założenie z kroku 1. Ścieżka B przyjmie ją łatwiej (nadpisanie `priceOn` dla `IMAX`), ścieżka A musiałaby znać format w polityce dnia.
- Poza kontraktem, ale warto wiedzieć: start dla `day == null` liczył cenę jak dla zwykłego dnia, a `switch` w kroku 1 rzuca `NullPointerException`. Dla `format == null` start rzucał `NullPointerException`, a `Format.of` w kroku 3 rzuca `IllegalArgumentException`. Dzień i format są wymagane, więc te różnice akceptujemy.

## Testy

- `S20EquivalenceTest` - `start`, `step1`, `step2` (Strategia) i `step3` (typ formatu) dają te same ceny dla każdego formatu w zwykły dzień, we wtorek i w weekend oraz ten sam wyjątek dla nieznanego formatu (`4DX`).
- `S20SolutionTest` - na ścieżce A nowa akcja („środa seniora” -5.00) to jedna lambda i własny kalendarz, a wtorek dalej ma zniżkę; na ścieżce B cała wiedza o formacie jest w jednej stałej (`Format.of("IMAX").priceOn(SATURDAY)`).

## Efekt

Obie ścieżki są równoważne w zachowaniu, a różnią się kosztem przyszłej zmiany: A tanio przyjmuje nowe akcje dniowe, B nowe formaty. Najważniejszy wynik sceny to pytanie, które warto zadawać przed każdym wzorcem z tego modułu: co się tu naprawdę zmienia i jak często? Na koniec modułu warto przypisać każdą scenę do wiersza tej mapy decyzji.
