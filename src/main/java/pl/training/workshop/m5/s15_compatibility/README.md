# Moduł 5, scena s15. Zgodność binarna, refleksja i adnotacje

**Technika:** przygotowanie refleksji, Pull Up Method z adnotacją, Generalize Parameter Type, przestarzałe przeciążenie delegujące · **Slajd:** 5. Zgodność zmian hierarchii z istniejącymi klientami
**Kod:** `start/TicketExporter.java`, `start/BoxOfficeApi.java`, bilety w `start/`; kontrakt sceny: `Column.java` · **Test:** `scripts/warsztat.sh test m5/s15` (albo ⌃R w IntelliJ na `S15SolutionTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/05-refaktoryzacje-hierarchii-klas.md`, sekcja „Scena s15”

## Teoria

Zmiana poprawna dla kodu w repozytorium może zepsuć klientów, których kompilator nie widzi. Zgodność ma kilka warstw: zachowanie, źródło (kod klienta się kompiluje), binaria (wcześniej skompilowany klient działa), refleksja i adnotacje (framework znajduje metodę), zapisane dane. Pełny build projektu sprawdza tylko warstwę źródłową.

Plik `.class` klienta odwołuje się do metody po klasie, nazwie i pełnym opisie typów parametrów i wyniku (deskryptorze). Pull Up jest zwykle zgodny binarnie dla wywołań, bo maszyna wirtualna szuka metody także w nadklasach. Push Down, zmiana typu parametru albo wyniku i usunięcie klasy łamią stare binaria. Refleksja widzi jeszcze więcej: `getDeclaredMethods()` zwraca tylko metody zadeklarowane w danej klasie, więc Pull Up "ukrywa" przed nią metodę.

Zgodność binarną bibliotek sprawdzają automatycznie narzędzia typu japicmp albo Revapi. Starą sygnaturę zostawia się na okres przejściowy jako przestarzałe przeciążenie, które deleguje do nowej metody, a jej usunięcie to osobna, zapowiedziana zmiana łamiąca.

## Sytuacja

Biblioteka kasowa: `StandardTicket` i `StudentTicket` deklarują własne `price()` z adnotacją `@Column("cena")`. `TicketExporter` szuka kolumn w klasie obiektu:

```java
Method[] candidates = ticket.getClass().getDeclaredMethods();   // tylko klasa obiektu
```

`BoxOfficeApi.quote(StudentTicket)` jest używane przez skompilowane wtyczki partnerów, których nie przebudujemy. Chcemy przenieść `price()` do bazy i pozwolić wyceniać każdy bilet, nie psując ani eksportu, ani wtyczek.

Scena jest nietypowa: główną demonstracją jest `S15SolutionTest`. Kompiluje on (przez `javax.tools`) wtyczkę przeciw jednej wersji API (pliki ze `stepN` z pakietem zmienionym na `api`) i uruchamia ją z inną, jak przy podmianie pliku JAR na serwerze.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m5/s15 0 1` (0 = start).

1. **Przygotowanie refleksji (`step1`).** `TicketExporter` używa `getMethods()` zamiast `getDeclaredMethods()`.
   **Dlaczego:** `getMethods()` zwraca też publiczne metody odziedziczone. Wynik eksportu się nie zmienia, ale eksporter jest gotowy na przeniesienie metody. Ukryty kontrakt zabezpieczamy przed ruchem, a nie po awarii.
2. **Pull Up `price()` z adnotacją (`step2`).** Procent zniżki trafia do `discountPercent()` (Extract Method), a jedno `@Column("cena") public final Money price()` do `Ticket`.
   **Dlaczego:** wtyczka skompilowana przeciw `step1` działa z `step2`, bo `StudentTicket.price()` znajduje się w nadklasie. Ale `getDeclaredMethods()` na podklasie już nie widzi kolumny, więc eksporter ze start by ją zgubił.
3. **Generalize Parameter Type (`step3`).** `quote(StudentTicket)` zmienia się na `quote(Ticket)`.
   **Dlaczego:** cały projekt się kompiluje, a po rekompilacji wtyczka działa (zgodność źródłowa). Stara wtyczka dostaje jednak `NoSuchMethodError`, bo deskryptor `quote(StudentTicket)` zniknął.
4. **Przestarzałe przeciążenie delegujące (`step4`).** Wraca `@Deprecated(since = "2.0") quote(StudentTicket)`, które woła `quote((Ticket) ticket)`.
   **Dlaczego:** stare binaria znów znajdują swój deskryptor, a nowi klienci dostają ostrzeżenie. Rzutowanie jest konieczne, inaczej metoda wywołałaby samą siebie.

## Na co uważać

- Zgodność binarna nie dowodzi zgodności źródłowej ani zachowania, i odwrotnie. Każdą warstwę sprawdza się osobno.
- `@Inherited` nie pomoże: działa tylko dla adnotacji klas, a nie metod.
- Nowy klient z argumentem typu `StudentTicket` wybierze przestarzałe przeciążenie, bo jest bardziej szczegółowe (scena s09).
- `getMethods()` widzi tylko metody publiczne. Eksporter oparty na metodach chronionych wymagałby przejścia po nadklasach.
- `getDeclaringClass()`, `getDeclaredMethods()`, adnotacje metod i metody bridge zmieniają się przy każdym ruchu metody.

## Testy

- `S15EquivalenceTest` - ten sam kod klienta skompilowany z każdym wariantem daje ten sam wiersz eksportu (`Amator;cena=18.75`, `Diuna;cena=40.00`) i tę samą wycenę. To równoważność na poziomie źródła.
- `S15SolutionTest` - zgodność binarna i refleksyjna: Pull Up nie psuje starej wtyczki, Generalize Parameter Type ją psuje (`NoSuchMethodError`), po rekompilacji działa, przeciążenie z kroku 4 przywraca działanie starej wtyczki, a `getDeclaredMethods()` po Pull Up nie widzi kolumny w podklasie.

## Efekt

Eksporter odporny na przesunięcia metod, `price()` w bazie, API przyjmujące każdy `Ticket` i przejściowe przeciążenie dla starych wtyczek. Każda warstwa zgodności jest sprawdzona osobnym testem.
