# Moduł 5, scena s12. Generyki i metody bridge

**Technika:** Extract Interface z parametrem typu, filtr `isBridge()`, jawny kontrakt zamiast refleksji · **Slajd:** 5. Zgodność zmian hierarchii z istniejącymi klientami (metody pomostowe); 5. Użycia hierarchii poza deklaracjami klas
**Kod:** `start/RuleRegistry.java`, `start/StandardRule.java`, `start/StudentRule.java`; kontrakt sceny: `Ticket.java`, `StandardTicket.java`, `StudentTicket.java` · **Test:** `scripts/warsztat.sh test m5/s12` (albo ⌃R w IntelliJ na `S12SolutionTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/05-refaktoryzacje-hierarchii-klas.md`, sekcja „Scena s12”

## Teoria

Generyki w Javie istnieją tylko w kompilatorze. W bajtkodzie parametr typu zostaje zastąpiony swoim ograniczeniem (erasure): `apply(T ticket)` z `T extends Ticket` to w pliku `.class` metoda `apply(Ticket)`. Klasa, która implementuje `PriceRule<StudentTicket>`, ma w kodzie `apply(StudentTicket)`, a maszyna wirtualna potrzebuje `apply(Ticket)`.

Dlatego kompilator dodaje syntetyczną metodę bridge (pomostową) `apply(Ticket)`, która rzutuje argument i woła właściwą metodę. Źródło jej nie pokazuje, ale widzą ją refleksja (`getDeclaredMethods()`), `javap -p` i stack trace. Metody bridge powstają też przy kowariantnym typie zwracanym i przy `Comparable<T>`.

Kod, który przegląda metody klasy refleksją, musi filtrować `isBridge()` (albo `isSynthetic()`). Lepiej jednak zastąpić zgadywanie z sygnatur jawnym kontraktem: niech obiekt sam powie, czego dotyczy. Frameworki zwykle robią ten filtr, własny kod legacy często nie.

## Sytuacja

Reguły cenowe `StandardRule` i `StudentRule` nie mają wspólnego typu. `RuleRegistry` znajduje je refleksją:

```java
for (Method method : rule.getClass().getDeclaredMethods()) {
    if (method.getName().equals("apply")) {
        this.rules.put(method.getParameterTypes()[0], rule);
    }
}
```

Działa, dopóki w klasie reguły jest dokładnie jedna metoda `apply`. Dla biletu bez reguły `price(...)` kończy się `NullPointerException`. Typy biletów (`Ticket`, `StandardTicket`, `StudentTicket`) leżą poza `start` i `stepN`, bo są stabilnym kontraktem sceny.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m5/s12 0 1` (0 = start).

1. **Extract Interface z generykami i naprawa refleksji (`step1`).** Powstaje `PriceRule<T extends Ticket>` z `apply(T)`, reguły implementują `PriceRule<StandardTicket>` i `PriceRule<StudentTicket>`. Test robi się czerwony: `supportedTypes()` zwraca też `"Ticket"`. Do warunku w `RuleRegistry` dochodzi `&& !method.isBridge()`.
   **Dlaczego:** tak wygląda pułapka refleksji po wprowadzeniu hierarchii generycznej. Snapshot `step1` zawiera już poprawkę, ale warto pokazać czerwony test przed nią.
2. **Jawny kontrakt zamiast refleksji (`step2`).** `PriceRule` dostaje `Class<T> ticketType()`, reguły ją implementują. `RuleRegistry` przyjmuje `PriceRule<?>...`, rejestruje regułę pod `ticketType()` i zgłasza `IllegalStateException`, gdy reguły brak.
   **Dlaczego:** rejestr nie zgaduje już typu z sygnatury, więc metody syntetyczne przestają mieć znaczenie. Rzutowanie jest w jednym miejscu (`ticketType().cast(ticket)`) i kod kompiluje się bez ostrzeżeń `unchecked`.

## Na co uważać

- Surowe wywołanie metody bridge z niewłaściwym biletem kończy się `ClassCastException` (test to pokazuje).
- Przeniesienie metody w hierarchii generycznej zmienia, gdzie i czy powstaje bridge. Kod szukający metod po nazwie zobaczy co innego.
- Krok 2 dodaje obowiązek: każda reguła musi deklarować swój typ biletu.
- `getDeclaredMethods()` nie gwarantuje kolejności metod. Po kroku 1 bez filtra obie reguły zapisują się dodatkowo pod kluczem `Ticket` i o tym, która wygra, decyduje przypadek.

## Testy

- `S12EquivalenceTest` - cena biletu normalnego i studenckiego oraz lista obsługiwanych typów są identyczne w start i każdym kroku.
- `S12SolutionTest` - pokazuje dwie metody `apply` w klasie reguły po kroku 1 (jedna to bridge z parametrem `Ticket`), wynik naiwnego skanu refleksją, `ClassCastException` przy surowym wywołaniu mostu i czytelny `IllegalStateException` w rozwiązaniu, gdy reguły brak.

## Efekt

`PriceRule<T>` z `ticketType()`. Rejestr nie używa refleksji, więc metody syntetyczne nie mają znaczenia, a brak reguły kończy się czytelnym komunikatem.
