# Moduł 5, scena s05. Extract Subclass - premiera z gościem

**Technika:** Replace Constructor with Factory Method, Extract Subclass, Push Down, usunięcie flagi · **Slajd:** 5.4
**Kod:** `start/Screening.java`, `start/Programme.java` · **Test:** `scripts/warsztat.sh test m5/s05` (albo ⌃R w IntelliJ na `S05EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/05-refaktoryzacje-hierarchii-klas.md`, sekcja „Scena s05”

## Teoria

Extract Subclass tworzy podklasę dla części obiektów, które mają dodatkowy stan lub zachowanie. Typowe objawy: pole znacznikowe (flaga typu `boolean premiere`) i pola, które dla części obiektów są zawsze `null`, a w metodach powtarza się ten sam warunek po fladze.

Warunek użycia: wariant musi być stały przez całe życie obiektu. Seans, który "staje się" premierą po ogłoszeniu gościa, to rola zmienna w czasie, czyli State albo Strategy, a nie podklasa. Kilka niezależnych osi (premiera, maraton, seans dla szkół) prowadzi do eksplozji podklas i wtedy lepsza jest kompozycja.

Bezpieczna kolejność: najpierw punkty tworzenia (fabryki), bo to one wybiorą klasę obiektu. Potem pusta podklasa, potem zachowanie, na końcu stan i flaga. Ruch celowo zmienia klasę obiektów premierowych, co widzą `getClass()`, `equals` oparte na klasie, ORM i serializacja.

## Sytuacja

`Screening` ma flagę `premiere` i pole `guest`, które ma sens tylko dla premier:

```java
public Screening(String title, String format, boolean premiere, String guest)
...
return premiere ? base.plus(Money.of("15.00")) : base;
```

Cena i opis powtarzają `if (premiere)`. `Programme` sam tłumaczy "jest gość" na flagę i przekazuje `null` dla zwykłego seansu. Konstruktor da się wywołać niespójnie, np. premiera bez gościa. Reguła sceny: premiera kosztuje 15.00 więcej niż zwykły seans w tym samym formacie.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m5/s05 0 1` (0 = start).

1. **Replace Constructor with Factory Method (`step1`).** `Screening` dostaje fabryki `regular(title, format)` i `premiere(title, format, guest)`, konstruktor staje się prywatny. `Programme` wybiera fabrykę.
   **Dlaczego:** fabryka to jedno miejsce, które za chwilę wybierze klasę obiektu. Klient przestaje przekazywać flagę i `null`. Od tego kroku `Programme` już się nie zmienia.
2. **Extract Subclass (`step2`).** Powstaje pusta `PremiereScreening extends Screening`. `Screening` jest `sealed ... permits PremiereScreening`, konstruktor `protected`, a fabryka `premiere(...)` zwraca podklasę.
   **Dlaczego:** logika się nie zmienia, zmienia się tylko klasa obiektów premierowych. `sealed` mówi wprost, że innych wariantów nie ma.
3. **Push Down opisu i pola `guest` (`step3`).** `PremiereScreening` nadpisuje `describe()` i dokleja informację o gościu. Pole `guest` przechodzi do podklasy, a konstruktor bazy traci ten parametr.
   **Dlaczego:** najpierw zachowanie, potem stan (jak w scenie s03). Zwykły seans nie ma już pola, które zawsze było `null`.
4. **Usunięcie flagi (`step4`).** `PremiereScreening` nadpisuje `price()` i dodaje `PREMIERE_SURCHARGE` (15.00). Baza liczy tylko cenę formatu, a pole `premiere` znika.
   **Dlaczego:** w kodzie nie ma już `if (premiere)`. Wariant wyraża klasa obiektu, a nie pole.

## Na co uważać

- Extract Subclass celowo zmienia klasę obiektu: `getClass()`, `equals` oparte na `getClass()`, dyskryminator ORM, JSON z polem typu, serializacja.
- Rola zmienna w czasie (seans, który staje się premierą) to nie podklasa.
- Fabryka `premiere(...)` nie sprawdza, czy gość nie jest `null`. Tu wystarcza, bo `Programme` wybiera premierę tylko z gościem, ale w API publicznym warto dodać walidację.
- Konstruktor `PremiereScreening` ma dostęp pakietowy, żeby obiekty powstawały wyłącznie przez fabrykę.

## Testy

- `S05EquivalenceTest` - linia repertuaru (opis i cena) dla zwykłego seansu IMAX, premiery 2D i premiery 3D jest identyczna w start i każdym kroku.
- `S05SolutionTest` - w kroku 1 obie fabryki zwracają tę samą klasę; w rozwiązaniu `premiere(...)` zwraca `PremiereScreening`, `regular(...)` zwraca `Screening`, baza nie ma pól `guest` ani `premiere`, a `getPermittedSubclasses()` zwraca tylko `PremiereScreening`.

## Efekt

`Screening` zna tylko zwykły seans, a `PremiereScreening` dodaje gościa i dopłatę. Klient nie zmienił się od kroku 1, bo tworzy obiekty przez fabryki.
