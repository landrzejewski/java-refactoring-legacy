# Moduł 6, scena s11. Transparent vs Safe Composite - add() na liściu

**Technika:** Kompozyt przezroczysty i bezpieczny (GoF), Push Down Method, Remove Setting Method · **Slajd:** 6.9
**Kod:** `start/MenuComponent.java` · **Test:** `scripts/warsztat.sh test m6/s11` (albo ⌃R w IntelliJ na `S11EquivalenceTest` i `S11SolutionTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.md`, sekcja „Scena s11”

## Teoria

Kompozyt (Composite) składa obiekty w drzewo i pozwala traktować pojedynczy element i grupę tak samo. **Komponent** (`MenuComponent`) to wspólny typ. **Liść** (`Product`) nie ma elementów podrzędnych. **Kompozyt** (`Combo`) przechowuje elementy i liczy wynik, wołając tę samą operację na każdym z nich.

Autorzy katalogu GoF opisują wybór miejsca dla operacji na dzieciach (`add`, `children`). W **kompozycie przezroczystym** (transparent) są one we wspólnym typie: klient obsługuje każdy węzeł tak samo, ale `add` na liściu kompiluje się i wybucha dopiero w działaniu. W **kompozycie bezpiecznym** (safe) są tylko w węźle: dodanie do liścia jest błędem kompilacji, ale klient, który chce dodawać, musi wiedzieć, że ma w ręku węzeł.

Gdy drzewo powstaje raz i potem się nie zmienia, wybór znika: węzły dostają dzieci w konstruktorze i nie mają `add` wcale. Budowę takiego drzewa może przejąć Budowniczy (scena s06).

Kiedy to przesada: jeśli zestaw nigdy nie zawiera innych zestawów, cała hierarchia komponentów jest zbędna. Wystarczy zestaw z listą produktów.

## Sytuacja

`MenuComponent` ma `add` i `children`. Liść je dziedziczy:

```java
public void add(MenuComponent child) {
    throw new UnsupportedOperationException("cannot add to " + name());
}
```

`ComboCatalog` trzyma wszystkie zmienne jako `MenuComponent`. Nic nie chroni przed `nachos.add(sos)`: kod się skompiluje, a błąd wyjdzie dopiero przy wywołaniu, np. w kasie. Do tego bazowe `describe()` pyta o `children()`, więc liść musi udawać pusty węzeł.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m6/s11 0 1` (0 = start).

1. **Push Down Method: kompozyt bezpieczny (`step1`).** `add` i `children` przechodzą z `MenuComponent` do `Combo` (w IntelliJ Refactor | Push Members Down). Bazowe `describe()` opisuje tylko węzeł, a `Combo` nadpisuje je i dopisuje dzieci. W `ComboCatalog` zmienne, do których dodajemy dzieci, dostają typ `Combo`.
   **Dlaczego:** błąd przenosi się z działania do kompilacji. `find` nadal zwraca `MenuComponent`, bo kto tylko czyta cenę i opis, nie musi znać rodzaju węzła. Opis i cena zestawów bez zmian.
2. **Remove Setting Method dla kolekcji: kompozyt niezmienny (`step2`).** `MenuComponent` staje się `sealed interface`, `Product` i `Combo` rekordami. `Combo` dostaje dzieci w konstruktorze (kopia `List.copyOf`) i metodę `Combo.of(name, children...)`. `add` znika zupełnie, a `ComboCatalog` zapisuje drzewa zagnieżdżonymi wywołaniami `Combo.of`.
   **Dlaczego:** w tej scenie drzewo powstaje raz, w katalogu, więc nikt nie potrzebuje `add`. Kształt kodu odpowiada kształtowi zestawu, a zestawu nie da się zmienić po zbudowaniu.

## Na co uważać

- Rzutowanie `(Combo) component` w kliencie zamiast poprawienia typów to kompozyt przezroczysty w przebraniu: klient znów sam rozróżnia rodzaje węzłów.
- Kompozyt przezroczysty z pustym `add()` (bez wyjątku) jest gorszy niż z wyjątkiem: dziecko po cichu ginie.
- Bezpieczny kompozyt chroni liść, ale nie kształt drzewa: `combo.add(combo)` w kroku 1 się skompiluje i da nieskończoną rekurencję w `price()`. W kroku 2 cykl jest niemożliwy, bo węzeł powstaje dopiero po swoich dzieciach.
- Rekordy zmieniają równość: po kroku 2 dwa produkty `Cola 9.00` są równe według `equals`, w start nie były. Test opisu tego nie widzi, ale zbiór produktów zachowałby się inaczej.
- Kiedy kompozyt przezroczysty jest lepszy: gdy klient obsługuje drzewo ogólnie i nie zna rodzajów węzłów, np. edytor drzewa albo czytnik, który dodaje dzieci do węzła wskazanego w danych.

## Testy

- `S11EquivalenceTest` - opis z ceną dla zestawu z podzestawem, zestawu płaskiego i pojedynczego produktu, w start i obu krokach.
- `S11SolutionTest` - `transparentCompositeFailsAtRuntime` dokumentuje pułapkę start (wyjątek „cannot add to Nachos”); po `scripts/warsztat.sh jump` albo `next` test jest pomijany (JUnit: „aborted”), bo start nie ma już `add` na liściu. `safeCompositeHasNoAddOnLeafOrCommonType` sprawdza, że w kroku 1 `add` nie mają ani `Product`, ani `MenuComponent`, a `Combo` wciąż je ma. `immutableCompositeHasNoAddAtAll` sprawdza, że w kroku 2 `Combo` nie ma `add`, a lista dzieci jest tylko do odczytu.

## Efekt

Dodanie dziecka do produktu przestaje się kompilować, a w wersji niezmiennej zestaw w ogóle nie ma `add`. Wybór między wariantami zależy od tego, czy drzewo zmienia się po zbudowaniu: jeśli tak, kompozyt bezpieczny z kroku 1, jeśli nie, kompozyt niezmienny z kroku 2.
