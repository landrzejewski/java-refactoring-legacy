# Moduł 6, scena s13. Extract Composite - kontenery programu

**Technika:** Extract Composite (Kerievsky), Extract Superclass, Pull Up Field, Pull Up Method · **Slajd:** 6.16
**Kod:** `start/Marathon.java`, `start/ShortsBlock.java` · **Test:** `scripts/warsztat.sh test m6/s13` (albo ⌃R w IntelliJ na `S13EquivalenceTest` i `S13SolutionTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.md`, sekcja „Scena s13”

## Teoria

Gdy kilka klas samodzielnie realizuje Kompozyt, każda ma własną listę dzieci, własną metodę dodającą i własne pętle. Każda nowa operacja na dzieciach (usuwanie, liczenie elementów w poddrzewie) trzeba dopisać w każdej klasie osobno, a kopie z czasem zaczynają się różnić.

Extract Composite (Kerievsky) wydziela wspólną klasę bazową kompozytu. Mechanika: Extract Superclass, potem Pull Up Field dla listy dzieci i Pull Up Method dla metod, które w podklasach są identyczne. Operacje, które tylko **wyglądają** podobnie, zostają w podklasach. To szczególny przypadek Extract Superclass, więc podklasy muszą być prawdziwymi podtypami wspólnego pojęcia (zasada podstawienia Liskov).

Przed przeniesieniem porównuje się kontrakty kolekcji, a nie tekst: jeśli jedna klasa odrzucała `null`, a druga nie, albo jedna zwracała kopię listy, a druga oryginał, ujednolicenie zmienia zachowanie jednej z nich.

Kiedy to przesada: przy jednym kontenerze nadklasa nic nie daje. Extract Composite opłaca się, gdy kontenerów jest kilka i dochodzą nowe operacje na dzieciach.

## Sytuacja

Program kina składa się z filmów (`Film`, liść) i kontenerów: maratonu (`Marathon`) i bloku krótkich metraży (`ShortsBlock`). Oba kontenery mają tę samą obsługę dzieci: listę, `add` z kontrolą `null`, `children()` zwracające kopię, pętlę sumującą minuty i opis. Różnią się tylko regułą czasu: maraton dolicza 15 minut przerwy między pozycjami.

```java
return children.isEmpty() ? 0 : total + 15 * (children.size() - 1);
```

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m6/s13 0 1` (0 = start).

1. **Extract Superclass z obsługą dzieci (`step1`).** Nowa klasa `CompositeProgramItem` implementuje `ProgramItem` i przejmuje pole `children` (Pull Up Field) oraz `add` i `children()` (Pull Up Method), obie `final`. `Marathon` i `ShortsBlock` dziedziczą po niej i korzystają z `children()`.
   **Dlaczego:** w obu klasach te elementy były identyczne, łącznie z kontraktem (brak `null`, kopia listy). Zarządzanie dziećmi jest w nadklasie kompozytu, a nie w `ProgramItem`, więc to kompozyt bezpieczny (scena s11).
2. **Podciągnięcie reszty wspólnego kodu (`step2`).** Do nadklasy trafia pole `name` z chronionym konstruktorem (Pull Up Field, Pull Up Constructor Body), wspólna pętla jako `childrenMinutes()` (Extract Method, Pull Up Method) i finalne `describe()` z hookiem `label()` (Form Template Method, scena s16). `minutes()` zostaje w podklasach.
   **Dlaczego:** pętla sumująca jest wspólna, ale cała reguła czasu nie. Podciągnięcie całego `minutes()` zabrałoby maratonowi przerwy, a parametr „czy doliczać przerwy” ukryłby dwie reguły pod jedną nazwą.

## Na co uważać

- Podobny tekst to nie to samo znaczenie: porównuj reguły, a nie linie kodu.
- Wykrywanie cykli (maraton zawierający sam siebie) to osobna zmiana zachowania z własnym testem, a nie część Extract Composite.
- Nowy kontener, np. „blok z przerwą na reklamy co drugi film”, pasuje do nadklasy tylko wtedy, gdy jego różnica mieści się w `minutes()` i `label()`. Jeśli wymaga innego zarządzania dziećmi, nadklasa przestaje pomagać.

## Testy

- `S13EquivalenceTest` - czas i opis w start i obu krokach: maraton z przerwą, blok bez przerw, zagnieżdżenie (maraton z blokiem w środku) i pusty maraton.
- `S13SolutionTest` - `everyContainerRejectsNullChild` i `childrenViewIsACopy` sprawdzają wspólny kontrakt dzieci w kroku 2. `childManagementLivesOnlyInTheBaseClass` dowodzi tezy sceny: `Marathon` i `ShortsBlock` nie mają już własnych pól ani metod `add` i `children`, ale każda ma własne `minutes()`.

## Efekt

Lista dzieci, `add`, nazwa i szkielet opisu są w jednym miejscu, a `Marathon` i `ShortsBlock` mają tylko regułę czasu i etykietę. Nowa operacja na dzieciach to jedna metoda w `CompositeProgramItem`.
