# Moduł 5, scena s16. Serializacja i proxy - hierarchia jako format danych

**Technika:** Extract Superclass i Pull Up Field (pułapka), Serialization Proxy, Extract Interface dla dynamicznego proxy · **Slajd:** 5. Hierarchia klas w zapisanych danych; 5. Zgodność zmian hierarchii z istniejącymi klientami
**Kod:** `start/StudentTicket.java`, `start/TicketPricing.java` · **Test:** `scripts/warsztat.sh test m5/s16` (albo ⌃R w IntelliJ na `S16SolutionTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/05-refaktoryzacje-hierarchii-klas.md`, sekcja „Scena s16”

## Teoria

Serializacja Javy zapisuje obiekt jako opis klasy (nazwa i `serialVersionUID`) oraz pola każdego poziomu hierarchii w osobnym segmencie. Hierarchia klasy staje się więc częścią formatu zapisanych danych: sesji HTTP, cache, wiadomości w kolejce. Jeśli `serialVersionUID` nie jest zadeklarowany, liczy się go ze struktury klasy i każde przeniesienie pola kończy się `InvalidClassException`. Jeśli jest zadeklarowany i stały, odczyt się udaje, ale pole przeniesione na inny poziom dostaje wartość domyślną, np. `null`, bez żadnego błędu.

Serialization Proxy (Bloch, "Effective Java") oddziela format od struktury klas. Do strumienia trafia mały, płaski obiekt (tu rekord), a przy odczycie oryginał powstaje przez publiczny konstruktor, z jego walidacją. Przyszłe ruchy w hierarchii nie zmieniają wtedy formatu.

Druga część sceny dotyczy proxy w czasie działania. `java.lang.reflect.Proxy` opakowuje tylko interfejsy. Proxy klasowe (CGLIB, ByteBuddy w Spring AOP i Hibernate) tworzy podklasę, więc nie ruszy klasy ani metody `final`. Extract Interface pozwala opakować serwis bez usuwania `final`.

## Sytuacja

`StudentTicket implements Serializable` (UID 1L) ma pola `title`, `seat`, `studentId`. Dane zapisane przez tę wersję już istnieją: `S16SolutionTest` trzyma taki bilet jako stałą Base64 ("plik .ser z wersji 1"). Planujemy wydzielić nadklasę `Ticket` z polami `title` i `seat`.

`TicketPricing` to klasa `final` bez interfejsu. Kontener chce ją opakować audytem wywołań:

```java
public final class TicketPricing {
    public Money studentPrice(Money basePrice) { ... }
}
```

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m5/s16 0 1` (0 = start).

1. **Extract Superclass i Pull Up Field (`step1`).** Powstaje abstrakcyjna `Ticket implements Serializable` (UID 1L) z polami `title`, `seat` i akcesorami. `StudentTicket` dziedziczy po niej, zostaje z `studentId` i dotychczasowym UID 1L.
   **Dlaczego:** to ruch poprawny dla kodu, a groźny dla danych. Stare dane czytane przez tę wersję dają `"null null (legitymacja S-123)"`, bez wyjątku. Stały UID zapobiega błędowi, ale nie przenosi stanu między segmentami.
2. **Serialization Proxy (`step2`).** `StudentTicket` dostaje prywatny rekord `SerializedForm` z trzema napisami, `writeReplace()` (zapis przez rekord), `readResolve()` w rekordzie (odczyt przez publiczny konstruktor) i `readObject(...)`, które odrzuca strumień z pominięciem rekordu. `Ticket` przestaje być `Serializable`, a UID biletu rośnie do 2L.
   **Dlaczego:** hierarchia przestaje być formatem danych. Podniesiony UID to świadoma deklaracja nowego formatu: stare dane są odrzucane głośno (`InvalidClassException`), a nie czytane z utratą pól.
3. **Extract Interface dla dynamicznego proxy (`step3`).** Powstaje `Pricing` z `studentPrice`, a `TicketPricing` go implementuje i zostaje `final`.
   **Dlaczego:** proxy JDK opakowuje interfejs, więc nie potrzebuje podklasy. Audyt działa bez usuwania `final`.

## Na co uważać

- Zachowanie świadomie się zmienia: po kroku 2 stare dane nie dają się odczytać. Ich migracja (czytnik wersji 1 albo konwersja offline) to osobne zadanie.
- `final` dodane "dla bezpieczeństwa" przy refaktoryzacji potrafi po cichu wyłączyć transakcje, cache i lazy loading oparte na proxy klasowym.
- Wywołanie innej metody na `this` wewnątrz serwisu omija proxy (self-invocation), także po Extract Interface.
- Hierarchia encji JPA to też format danych: strategia dziedziczenia, kolumna rozróżniająca typ, tabele. Jej zmiana wymaga migracji.
- Dwie implementacje tej samej roli po Extract Interface to niejednoznaczne wstrzykiwanie w kontenerze DI.

## Testy

- `S16EquivalenceTest` - bilet zapisany i odczytany w tej samej wersji ma ten sam opis, a cena studencka jest taka sama w start i każdym kroku.
- `S16SolutionTest` - stare dane czytane przez `step1` tracą tytuł i miejsce bez wyjątku; `step2` odrzuca je `InvalidClassException` i nie zapisuje poziomu `Ticket` w strumieniu; proxy JDK nie opakuje klasy bez interfejsu (`IllegalArgumentException`), a po kroku 3 proxy audytowe liczy wywołania.

## Efekt

Postać serializowana to płaski rekord, niezależny od hierarchii. Serwis cenowy ma interfejs roli, który kontener może opakować bez dziedziczenia i bez usuwania `final`.
