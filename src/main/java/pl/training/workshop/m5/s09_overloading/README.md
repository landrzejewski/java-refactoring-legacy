# Moduł 5, scena s09. Overriding a overloading - pułapka po Extract Superclass

**Technika:** Replace Overloading with Overriding, `equals(Object)` z `@Override` · **Slajd:** 5. Wiązanie dynamiczne i statyczne; 5. Przeciążanie metod a zmiana hierarchii
**Kod:** `start/PriceList.java`, `start/Ticket.java`, `start/Checkout.java` · **Test:** `scripts/warsztat.sh test m5/s09` (albo ⌃R w IntelliJ na `S09SolutionTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/05-refaktoryzacje-hierarchii-klas.md`, sekcja „Scena s09”

## Teoria

Wywołanie metody w Javie jest rozstrzygane w dwóch etapach. Kompilator wybiera sygnaturę według typów deklarowanych (typów zmiennych i argumentów). W czasie działania maszyna wirtualna wybiera implementację tej sygnatury według klasy obiektu. Nadpisanie (override) działa w drugim etapie, przeciążenie (overload) w pierwszym.

Wybór przeciążenia zapada raz, podczas kompilacji, i zostaje zapisany w pliku `.class` klienta. Po Extract Superclass zmienne i kolekcje dostają typ ogólniejszy, a ten sam tekst wywołania, który dotąd wybierał wersję szczegółową, zaczyna wybierać ogólną. Kod kompiluje się bez ostrzeżeń, a testy wywołujące metodę na typie konkretnym dalej przechodzą.

Reguła: zachowanie zależne od rodzaju obiektu zapisujemy jako metodę nadpisywaną (`ticket.discountPercent()`), a nie jako przeciążenie w innej klasie. Każde nadpisanie oznaczamy `@Override`, bo wtedy pomyłka typu `equals(Ticket)` zamiast `equals(Object)` staje się błędem kompilacji.

## Sytuacja

Stan po Extract Superclass: `StudentTicket extends Ticket`. `PriceList` ma dwa przeciążenia, `price(Ticket)` i `price(StudentTicket)`. Dopóki klient miał `List<StudentTicket>`, działało. Po migracji na `List<Ticket>`:

```java
for (Ticket ticket : tickets) {
    total = total.plus(priceList.price(ticket));   // zawsze price(Ticket)
}
```

Student płaci pełną cenę. Druga pułapka: `Ticket.equals(Ticket other)` to przeciążenie, a nie nadpisanie `equals(Object)`. Bezpośrednie `a.equals(b)` działa, ale `List.contains`, `HashSet` i `HashMap` wołają `equals(Object)` i porównują tożsamość, więc `alreadyInCart` nie znajduje równego biletu.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m5/s09 0 1` (0 = start).

1. **Replace Overloading with Overriding (`step1`).** `Ticket` dostaje `discountPercent()` (0), `StudentTicket` je nadpisuje (25). `PriceList.price(Ticket)` liczy cenę ze zniżką z biletu, a przeciążenie dla `StudentTicket` znika.
   **Dlaczego:** implementację wybiera teraz maszyna wirtualna według klasy obiektu, więc typ zmiennej przestaje mieć znaczenie. `Checkout` się nie zmienia, a liczy poprawnie: 58.75 zamiast 65.00.
2. **`equals(Object)` z `@Override` (`step2`).** `equals(Ticket)` zastępuje `equals(Object)` porównujące `getClass()`, tytuł i cenę bazową, a obok `hashCode()` z tych samych pól.
   **Dlaczego:** kolekcje wołają `equals(Object)`. `@Override` sprawi, że kompilator wykryje błędny typ parametru. `getClass()` zamiast `instanceof`, bo bilet studencki i normalny to różne pozycje, a `instanceof` łamałoby symetrię `equals`.

## Na co uważać

- Zachowanie świadomie się zmienia: student dostaje zniżkę bez względu na typ referencji, a `alreadyInCart` znajduje równy bilet.
- `S09EquivalenceTest` jest zielony nawet dla start, bo woła `price` z argumentem typu `StudentTicket`. Testy przez typ bazowy wykrywają ten błąd, testy przez typ konkretny nie.
- Stary `.class` klienta woła dawną sygnaturę przeciążenia, nawet gdy dodamy nową, "lepszą".
- Po Pull Up metoda w podklasie może zacząć albo przestać nadpisywać metodę bazy. `@Override` to ujawni.

## Testy

- `S09EquivalenceTest` - cena biletu studenckiego wywołana z typem deklarowanym `StudentTicket` jest taka sama we wszystkich wariantach (tak wyglądał klient przed Extract Superclass).
- `S09SolutionTest` - testy `start...` dokumentują obie pułapki start (`price(Ticket)` wybrane po typie deklarowanym, `contains` nie widzi `equals(Ticket)`) i zrobią się czerwone, gdy naprawisz start na żywo; pozostałe pokazują dyspozycję dynamiczną w kroku 1 i działające `equals`/`hashCode` w rozwiązaniu.

## Efekt

Zniżka jest zachowaniem biletu, a nie decyzją cennika. Jedno `price(Ticket)` liczy poprawnie dla każdego typu deklarowanego, a bilety porównują się poprawnie w kolekcjach.
