# Moduł 5, scena s08. Replace Inheritance with Composition - licznik kliknięć

**Technika:** Replace Inheritance with Delegation (Fowler, wyd. 2: Replace Superclass with Delegate), Encapsulate Collection · **Slajd:** 5.7
**Kod:** `start/SeatSelection.java` · **Test:** `scripts/warsztat.sh test m5/s08` (albo ⌃R w IntelliJ na `S08SolutionTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/05-refaktoryzacje-hierarchii-klas.md`, sekcja „Scena s08”

## Teoria

Dziedziczenie odsłania podklasie szczegóły implementacji klasy bazowej. Poprawność podklasy zależy wtedy od tego, czy klasa bazowa woła własne metody (self-use), a to szczegół, który może się zmienić w nowej wersji biblioteki. Tak działa kruchość klasy bazowej (fragile base class). Bloch pokazuje to na podklasie `HashSet`, która liczy dodane elementy.

Kompozycja zastępuje relację "jest rodzajem" relacją "używa". Dawna klasa bazowa staje się prywatnym polem (delegatem), a nowa klasa udostępnia tylko operacje potrzebne jej klientom i przekazuje je do pola. Stosujemy ją, gdy `extends` służyło tylko wygodzie, a klasa bazowa nie została zaprojektowana do rozszerzania (np. pochodzi z JDK).

Delegowanie ma własne pułapki. Metoda zwracająca delegata pozwala ominąć opakowanie. Znikają odziedziczone `equals` i `hashCode`. Obiekt przestaje być podtypem dawnej klasy bazowej, więc nie jest to zgodny zamiennik.

## Sytuacja

`SeatSelection extends LinkedHashSet<String>` tylko po to, żeby mieć `add` i `contains` za darmo, i liczy kliknięcia klienta do analityki:

```java
@Override
public boolean addAll(Collection<? extends String> seats) {
    clicks += seats.size();
    return super.addAll(seats);   // wewnątrz woła nasze add(), więc clicks rośnie drugi raz
}
```

Dwa miejsca dodane przez `addAll` dają 4 kliknięcia. Do tego klient dostaje całe API zbioru: `clear()`, `remove()`, `retainAll()` zmieniają zbiór z pominięciem licznika.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m5/s08 0 1` (0 = start).

1. **Replace Inheritance with Delegation (`step1`).** `SeatSelection` nie dziedziczy już po `LinkedHashSet`, tylko trzyma prywatne `Set<String> seats`. `add`, `addAll`, `contains` i `size` delegują do pola. IntelliJ generuje też getter `getSeats()`.
   **Dlaczego:** wewnętrzne `add` z `LinkedHashSet.addAll` trafia teraz do delegata, a nie do naszej metody, więc hurtowy wybór liczy każde miejsce raz. Getter zostawiamy celowo, żeby pokazać pułapkę: `getSeats().add("Z1")` omija licznik.
2. **Encapsulate Collection i wąska fasada (`step2`).** `getSeats()` znika, a `seats()` zwraca niemodyfikowalną kopię `List.copyOf(seats)` w kolejności wyboru. Klasa jest `final`, a `addAll` to pętla po własnym `add`.
   **Dlaczego:** klient nie zmieni już stanu z pominięciem licznika. Kliknięcia liczy jedna metoda. Wołanie własnego `add` na `this` jest bezpieczne, bo klasa jest finalna.

## Na co uważać

- Zachowanie świadomie się zmienia: hurtowy wybór liczy każde miejsce raz, a nie dwa razy.
- Klienci tracą przypisywalność do `Set`, operacje `remove`, `clear`, `retainAll` oraz `equals` i `hashCode` zbioru. Tę listę trzeba wypisać i uzgodnić z klientami.
- Self-use w JDK nie jest obietnicą. Wynik start zależy od tego, czy `addAll` w danej wersji woła `add`.
- Metoda zwracająca obiekt delegata (getter, `stream()`, widok) pozwala ominąć opakowanie.
- `synchronized` w opakowaniu blokuje inny obiekt niż delegat.

## Testy

- `S08EquivalenceTest` - pojedyncze kliknięcia (`add`), także powtórne kliknięcie tego samego miejsca, dają tę samą liczbę miejsc i kliknięć w start i każdym kroku. Hurtowe `addAll` różni się celowo.
- `S08SolutionTest` - testy `start...` dokumentują pułapki start (`addAll` liczy podwójnie, odziedziczone `clear()` omija licznik) i zrobią się czerwone, gdy naprawisz start na żywo; pozostałe pokazują, że delegowanie liczy hurt raz, że wygenerowany getter wydaje delegata i że rozwiązanie nie jest już `Set` i zwraca niemodyfikowalną kopię.

## Efekt

Finalna klasa z prywatnym zbiorem, jawnym, wąskim API i defensywną kopią. Licznik nie zależy od szczegółów implementacji `LinkedHashSet`.
