# m6/s17 – Moduł lojalności z wzorcami „na zapas”: refaktoryzacja od wzorca

**Slajdy:** 6 (bez numeru) – Koszt wzorca i refaktoryzacja od wzorca (oraz „Refaktoryzacja do wzorca, w kierunku wzorca i od wzorca”)
**Technika:** refaktoryzacja od wzorca (Kerievsky): Inline Class, usunięcie interfejsu z jedną implementacją, Collapse Hierarchy (Fowler, punkt 5.6)
**Kod:** `start/LoyaltyService.java` · kontrakt (nie zmieniaj): `Loyalty`, `Tier`, konstruktor `LoyaltyService()`
**Test:** `scripts/warsztat.sh test m6/s17` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Każdy wzorzec wprowadza pośredniość. Wywołanie przechodzi przez interfejs, a czytelnik musi ustalić, która implementacja je obsłuży. Koszt jest uzasadniony, gdy wzorzec ułatwia zmiany, które w kodzie **rzeczywiście** zachodzą. Jeśli przewidywana zmiana nie nastąpiła, wzorzec jest kosztem bez korzyści (YAGNI, punkt 3.1).

Slajd wymienia znaki, że wzorzec jest zbędny:

- interfejs od dawna ma jedną implementację i powtarza metody jednej klasy;
- fabryka wywołuje jeden konstruktor bez żadnej reguły wyboru;
- większość metod implementacji zgłasza `UnsupportedOperationException`;
- dodanie wariantu nadal wymaga zmian w wielu miejscach;
- warianty, dla których wzorzec powstał, zostały usunięte.

Wzorzec usuwa się **tymi samymi małymi krokami**, którymi się go wprowadza. Klasę pośredniczącą wkleja się do klienta (Inline Class), interfejs z jedną implementacją usuwa, a hierarchię bez różnic spłaszcza (Collapse Hierarchy). To nadal refaktoryzacja: zachowanie nie może się zmienić.

## Sytuacja

Moduł lojalności powstał, gdy planowano programy partnerskie z innymi regułami punktów. Programy nie powstały, a pośrednictwo zostało:

- `PointsStrategyFactory.create()` zwraca zawsze `new DefaultPointsStrategy()`;
- `PointsStrategy` ma jedną implementację i jedną metodę;
- `AbstractPointsProcessor` (szkielet z hakiem `tierBonus` i metodą abstrakcyjną `multiplier`) ma jedną podklasę.

```java
private final AbstractPointsProcessor processor =
        new LoyaltyPointsProcessor(PointsStrategyFactory.create());
```

Żeby odpowiedzieć na pytanie „ile punktów dostaje stały klient za 100 zł?”, trzeba otworzyć pięć plików. Reguła bonusu jest rozdzielona na hak w klasie bazowej (`return 0`) i nadpisanie w podklasie.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę między krokami pokazuje `scripts/warsztat.sh diff m6/s17 0 1` (0 = start).

0. **Najpierw testy reguł.** `LoyaltyContractTest` zapisuje punkty za zamówienia (z granicą 100,00 zł i kwotą poniżej 10 zł), zwroty, bonus poziomu, komunikat błędu dla ujemnej kwoty i NPE dla braku poziomu. Grupa „struktura wariantu” pokazuje, które warstwy pośrednictwa jeszcze istnieją.
1. **Inline fabryki (`step1`).** `LoyaltyService` wywołuje `new DefaultPointsStrategy()` wprost, a `PointsStrategyFactory` znika.
   **Dlaczego:** fabryka bez reguły wyboru tylko ukrywa konstruktor. To najbezpieczniejszy ruch, bo fabryka nie miała własnej logiki.
2. **Usunięcie interfejsu z jedną implementacją (`step2`).** Interfejs `PointsStrategy` znika, a klasa `DefaultPointsStrategy` przejmuje jego nazwę. Deklaracje u klientów (`PointsStrategy strategy`) zostają bez zmian, zmienia się tylko wywołanie konstruktora.
   **Dlaczego:** interfejs powtarzał metodę jedynej klasy. Gdy pojawi się drugi program punktowy, interfejs wyodrębni się z powrotem (Extract Interface), już na podstawie prawdziwej różnicy.
3. **Collapse Hierarchy (`step3`).** `AbstractPointsProcessor` i `LoyaltyPointsProcessor` stają się jedną klasą `final`. `multiplier` jest prywatne, a `tierBonus` ma wersję z podklasy.
   **Dlaczego:** hierarchia bez drugiej podklasy nie wyraża żadnej zmienności. Reguła mnożnika i bonusu jest teraz w jednym pliku.

## Na co uważać

- **Przy spłaszczaniu zostaje wersja nadpisana, a nie domyślna.** Klasa bazowa miała hak `tierBonus` z `return 0`, a podklasa go nadpisywała. Skopiowanie metody z bazy zabrałoby stałym klientom bonus 100 punktów. Łapie to test `regularGetsTierBonus` (próba: `return 0` w `step3` daje czerwony test).
- **„Usunięcie” interfejsu przez zostawienie go obok.** Interfejs zostawiony „na wszelki wypadek” albo przemianowany na inny (`PointsRule`) to wciąż ten sam koszt. Łapie to test struktury `noSingleImplementationInterface` (próba: interfejs `PointsRule` z jedną implementacją w `step2` daje czerwony test).
- **Nie każdy interfejs z jedną implementacją jest zbędny.** Port do infrastruktury (bramka płatności, poczta) ma jedną implementację produkcyjną, ale jest szwem dla testów i granicą zależności (punkty 2.8 i 3.4). Tu tej roli nie pełni nic: strategia i procesor to czysta logika bez zależności.
- **Komunikaty i wyjątki należą do zachowania.** Przenoszona walidacja (`amount must not be negative: -1.00`) i NPE dla `null` zostają bez zmian (testy `negativeAmountIsRejected` i `nullTierFails`).
- **Nazwa `PointsStrategy` po kroku 2 już nie opisuje wzorca.** Zmiana na np. `PointsRule` to osobny Rename (punkt 4.4), wykonywany wtedy, gdy zespół się na nią zgodzi.

## Testy

- `LoyaltyContractTest` (abstrakcyjny) zawiera reguły punktów jako zwykłe `@Test` w grupach `@Nested`. Te same testy przechodzą dla start i każdego kroku.
- Grupa „struktura wariantu” czyta źródła pakietu wariantu przez `Sources` (bez komentarzy). Hook `stepsDone()` mówi, ile kroków wykonano:
  - od kroku 1 brak fabryki;
  - od kroku 2 brak interfejsu z dokładnie jedną implementacją;
  - w kroku 3 brak klas abstrakcyjnych.

  Wcześniejsze warianty pomijają te testy (`assumeTrue`). Dodatkowo `startHasAllLayers` dokumentuje, że start ma wszystkie trzy warstwy.

## Efekt

Regułę punktów czyta się w dwóch plikach: `PointsStrategy` (1 pkt za 10 zł) i `LoyaltyPointsProcessor` (mnożnik i bonus). Nowy program partnerski zaczyna się od Extract Interface na podstawie rzeczywistej różnicy, a nie od warstw zgadywanych trzy lata temu.

## Pytanie kontrolne

Kiedy usuwa się wzorzec (pytania kontrolne części 4–6, pytanie 7)? Po czym poznasz, że interfejs z jedną implementacją jest jednak potrzebny i powinien zostać?
