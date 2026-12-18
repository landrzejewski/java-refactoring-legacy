# m6/s16 – Bloki strony produktu z powieloną obsługą elementów podrzędnych: wyodrębnienie Kompozytu

**Slajdy:** 6.16 (Powtórzona obsługa elementów podrzędnych · Wyodrębnienie Kompozytu (Extract Composite) · Podobieństwo kodu a wspólna reguła) oraz 6 („Przebieg refaktoryzacji do wzorca”)
**Technika:** Extract Composite (Kerievsky), czyli Extract Superclass, Pull Up Field i Pull Up Method (Fowler)
**Kod:** `start/PageSection.java`, `start/FeatureList.java`, `start/PageEditor.java` · kontrakt (nie zmieniaj): `Block`, publiczne konstruktory i metody `Paragraph`, `PageSection`, `FeatureList`, `PageEditor`
**Test:** `scripts/warsztat.sh test m6/s16` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Kilka klas samodzielnie realizuje Kompozyt (punkt 6.9). Każda ma:

- własną listę elementów podrzędnych;
- własne `add`;
- własną pętlę po elementach.

Kod zarządzania kolekcją jest powielony. Każda nowa operacja, np. usuwanie elementu albo liczenie bloków w poddrzewie, trzeba dopisać w każdej klasie, a kopie z czasem zaczynają się różnić.

**Wyodrębnienie Kompozytu** (Extract Composite) przenosi to zarządzanie do wspólnej nadklasy w czterech ruchach:

1. Extract Superclass – nadklasa kompozytu;
2. Pull Up Field – pole kolekcji, z ujednoliceniem nazwy;
3. Pull Up Method – tylko metody **identyczne** w podklasach;
4. operacje, które tylko **wyglądają** podobnie, zostają w podklasach.

Slajd „Podobieństwo kodu a wspólna reguła” dodaje dwie przestrogi:

- **Podobna pętla to nie zawsze ta sama reguła.** Sekcja łączy teksty nową linią, a lista cech dodaje „- ” przed każdym elementem. Wspólna metoda z parametrem ukrywałaby dwie reguły pod jedną nazwą.
- **Ujednolicenie ujawnia różnice w zarządzaniu kolekcją:** żywa lista albo kopia, `null` odrzucany albo przyjmowany. Ustala się je testami przed przeniesieniem.

Podklasy muszą być rzeczywiście podtypami wspólnego pojęcia (LSP, punkt 3.2). Sekcja i lista cech oba są „blokiem z blokami w środku”.

## Sytuacja

CMS sklepu składa stronę produktu z bloków.

- **`PageSection`** ma tytuł i listę `children`. `add` odrzuca `null`, a getter `children()` zwraca **żywą** listę.
- **`FeatureList`** ma listę `items`. `add` po cichu pomija `null` (import z systemu PIM czasem przysyła puste cechy), a getter `items()` zwraca **kopię**.

`PageEditor` korzysta z żywej listy sekcji:

```java
public void appendDisclaimer(PageSection section) {
    section.children().add(new Paragraph(DISCLAIMER));
}
```

Redakcja chce dodać „zwiń/rozwiń” dla każdego bloku złożonego i licznik bloków w poddrzewie. Dziś trzeba je dopisać w dwóch klasach, a każda z nich zarządza kolekcją inaczej.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę między krokami pokazuje `scripts/warsztat.sh diff m6/s16 0 1` (0 = start).

0. **Najpierw testy różnic.** `PageBlocksContractTest` przypina tekst obu klas, łącznie z końcową nową linią pustej sekcji. Przypina też zastrzeżenie dopisywane przez edytor i wszystkie różnice w zarządzaniu kolekcją: `null` w sekcji, `null` w liście cech, żywą listę sekcji i kopię listy cech.
1. **`PageEditor` przez `add` (`step1`).** Edytor dopisuje blok przez `section.add(...)`, a nie przez listę z gettera.
   **Dlaczego:** to jedyny klient, który zależy od tego, że getter sekcji jest żywy. Bez tego ruchu krok 4 popsułby redakcję.
2. **Extract Superclass (`step2`).** Powstaje pusta `abstract class CompositeBlock implements Block`, a obie klasy po niej dziedziczą.
   **Dlaczego:** pusta nadklasa niczego nie zmienia w działaniu, a daje miejsce, do którego trafi wspólny kod.
3. **Pull Up Field i Pull Up Method (`step3`).** Pole trafia do nadklasy pod jedną nazwą `children`, a razem z nim `add` z regułą sekcji (`requireNonNull`). `FeatureList` nadpisuje `add` i pomija `null` tak jak wcześniej. Getter sekcji nadal zwraca żywą listę, więc pole jest na razie `protected`.
   **Dlaczego:** przenosimy tylko to, co identyczne. Różnica w regule `null` staje się jawnym nadpisaniem w jednym miejscu i czeka na decyzję właściciela reguły, zamiast zniknąć po cichu.
4. **Jedna reguła gettera (`step4`).** Pole staje się prywatne, a nadklasa dostaje `children()`, które zwraca `List.copyOf`. Żywy getter sekcji znika. `FeatureList.items()` zostaje jako nazwa używana przez szablony i deleguje do `children()`. `text()` zostaje w obu podklasach.
   **Dlaczego:** od teraz nikt z zewnątrz nie zmieni listy z pominięciem `add`. **Dla sekcji to już nie refaktoryzacja:** żywa lista zamienia się w kopię. To osobny commit i osobny test (hook `sectionChildrenIsCopy` w `Step4Test`), bezpieczny dopiero po kroku 1.

## Na co uważać

- **Kolejność kroków 1 i 4.** Gdyby getter zwracał kopię, zanim edytor przejdzie na `add`, zastrzeżenie przestałoby się pojawiać. Z `List.copyOf` kończy się to wyjątkiem w czasie działania, a z `new ArrayList<>(children)` zastrzeżenie po cichu znika ze strony. Łapie to test `disclaimerIsAppended` (próba: przywrócenie `children().add(...)` w `step4/PageEditor` daje `UnsupportedOperationException`).
- **Różnica w `null` przy Pull Up Method.** Przeniesienie `add` z sekcji bez nadpisania w liście cech sprawi, że import z PIM zacznie rzucać NPE. Łapie to test `featureListSkipsNull` (próba: usunięcie nadpisania w `step3/FeatureList` daje NPE „child”).
- **Wspólne `text()` z parametrem.** Kusi metoda `text(String prefix, String separator)` w nadklasie. To dwie reguły pod jedną nazwą (slajd 6.16, punkt 7.4). Testy `sectionJoinsWithNewLines`, `emptySectionEndsWithNewLine` i `featureListPrefixesItems` przypinają obie reguły z osobna, łącznie z końcową nową linią pustej sekcji.
- **Widok to nie kopia.** `Collections.unmodifiableList(children)` blokuje zapis, ale pokazuje późniejsze zmiany. `List.copyOf` daje stan z chwili wywołania (pytania kontrolne części 4–6, pytanie 2).
- **Stare nazwy publiczne.** `items()` zostaje, bo używają go szablony. Usunięcie to osobny krok po przełączeniu klientów.

## Testy

- `PageBlocksContractTest` (abstrakcyjny) ma trzy grupy `@Nested`:
  - tekst bloków;
  - redakcja;
  - zarządzanie kolekcją.

  Klasy różnią się nazwami metod (`children()` i `items()`), dlatego podklasy implementują hooki wywołujące właściwe metody wariantu.
- `sectionChildrenLiveOrCopy` rozgałęzia oczekiwanie według hooka `sectionChildrenIsCopy()`. Do `step3` getter sekcji jest żywy, w `step4` zwraca kopię. To świadoma zmiana zachowania w ostatnim kroku.

## Efekt

Zarządzanie elementami podrzędnymi jest w jednym miejscu (`CompositeBlock`). „Zwiń/rozwiń” i licznik bloków w poddrzewie dopisuje się raz, w nadklasie. Różnice, które naprawdę są regułami (tekst, pomijanie `null` w liście cech), zostały w podklasach i są widoczne jako jawne nadpisania.

## Pytanie kontrolne

Dlaczego podobieństwo kodu nie wystarcza do wyodrębnienia klasy bazowej? Którą z metod sekcji i listy cech przeniósłbyś do `CompositeBlock`, a którą zostawił i dlaczego (pytania kontrolne części 4–6, pytanie 3)?
